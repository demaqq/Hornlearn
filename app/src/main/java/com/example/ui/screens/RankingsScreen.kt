package com.example.ui.screens

import android.app.Activity
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.data.models.HornLanguage
import com.example.data.models.LeaderboardEntry
import com.example.data.repository.LeaderboardRepository
import com.example.i18n.LocalStrings
import com.example.ui.components.BackBar
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** Real learners only, and only those who chose to publish. */
@Composable
fun RankingsScreen(
    entries: List<LeaderboardEntry>, filter: String, repository: LeaderboardRepository,
    onFilter: (String) -> Unit, publish: suspend () -> Unit, onBack: () -> Unit
) {
    val s = LocalStrings.current
    val c = MaterialTheme.colorScheme
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var myId by remember { mutableStateOf(repository.getCurrentUser()?.uid) }
    var busy by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    val clientId = remember { googleClientId(context) }

    var askRemove by remember { mutableStateOf(false) }
    if (askRemove) AlertDialog({ askRemove = false }, {
        TextButton({
            askRemove = false; busy = true; failed = false
            scope.launch {
                try {
                    // Firebase asks for a recent sign-in before it deletes an account.
                    if (clientId != null) repository.reauthenticate(googleCredential(context, clientId))
                    repository.deleteAccount()
                    myId = null
                } catch (e: CancellationException) { throw e
                } catch (_: GetCredentialCancellationException) { // The learner changed their mind.
                } catch (_: Exception) { failed = true
                } finally { busy = false }
            }
        }) { Text(s.removeMe, color = c.error) }
    }, dismissButton = { TextButton({ askRemove = false }) { Text(s.cancel) } }, text = { Text(s.removeAsk) })

    Column(Modifier.fillMaxSize()) {
        BackBar(s.rankings, onBack)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                Text(s.onlyShared, color = c.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(10.dp))
                if (clientId != null) Button({
                    busy = true; failed = false
                    scope.launch {
                        try {
                            if (repository.getCurrentUser() == null) signIn(context, clientId, repository)
                            myId = repository.getCurrentUser()?.uid
                            publish()
                        } catch (e: CancellationException) { throw e
                        } catch (_: GetCredentialCancellationException) { // The learner closed the sign-in sheet.
                        } catch (_: Exception) { failed = true
                        } finally { busy = false }
                    }
                }, Modifier.fillMaxWidth().height(52.dp).testTag("publish_score"), enabled = !busy, shape = RoundedCornerShape(16.dp)) {
                    Text(if (myId == null) s.signIn else s.publish, textAlign = TextAlign.Center)
                }
                if (myId != null) TextButton({ askRemove = true }, Modifier.testTag("remove_account"), enabled = !busy) { Text(s.removeMe, color = c.error) }
                if (failed) Text(s.failed, color = c.error)
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    var open by remember { mutableStateOf(false) }
                    Box {
                        val current = HornLanguage.entries.firstOrNull { it.id == filter }
                        AssistChip({ open = true }, { Text(current?.nativeName ?: s.all) })
                        DropdownMenu(open, { open = false }) {
                            DropdownMenuItem({ Text(s.all) }, { onFilter("all"); open = false })
                            HornLanguage.entries.forEach { l -> DropdownMenuItem({ Text(l.nativeName) }, { onFilter(l.id); open = false }) }
                        }
                    }
                }
                if (entries.isEmpty()) Text(s.noScores, Modifier.fillMaxWidth().padding(vertical = 32.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
            }
            itemsIndexed(entries, key = { _, e -> e.userId }) { i, e ->
                Surface(shape = RoundedCornerShape(16.dp), color = if (e.userId == myId) c.primaryContainer else c.surface) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("${i + 1}", Modifier.width(40.dp), if (i < 3) c.secondary else c.onSurfaceVariant, style = MaterialTheme.typography.titleLarge)
                        Column(Modifier.weight(1f)) {
                            Text(e.displayName, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleMedium)
                            Text(HornLanguage.entries.firstOrNull { it.id == e.selectedLanguageId }?.nativeName ?: e.languageName, color = c.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                        }
                        Text("${e.totalXp} XP", style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
        }
    }
}

/** Created by google-services.json. Absent in a build without Firebase, where sign-in is hidden. */
@Suppress("DiscouragedApi")
private fun googleClientId(context: Context): String? =
    context.resources.getIdentifier("default_web_client_id", "string", context.packageName).takeIf { it != 0 }?.let(context::getString)

private suspend fun signIn(context: Context, clientId: String, repository: LeaderboardRepository) { repository.signInWithCredential(googleCredential(context, clientId)) }

private suspend fun googleCredential(context: Context, clientId: String): com.google.firebase.auth.AuthCredential {
    val request = GetCredentialRequest.Builder().addCredentialOption(GetSignInWithGoogleOption.Builder(clientId).build()).build()
    val credential = CredentialManager.create(context).getCredential(context as Activity, request).credential
    check(credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL)
    return GoogleAuthProvider.getCredential(GoogleIdTokenCredential.createFrom(credential.data).idToken, null)
}
