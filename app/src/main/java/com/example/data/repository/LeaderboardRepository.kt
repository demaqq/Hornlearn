package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.models.LeaderboardEntry
import com.example.util.OperationType
import com.example.util.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

class LeaderboardRepository(
    private val firestore: FirebaseFirestore? = null
) {
    constructor(context: Context) : this(
        try {
            val dbId = context.applicationContext.getString(R.string.firestore_database_id)
            if (dbId.isNotBlank() && dbId != "(default)") {
                FirebaseFirestore.getInstance(FirebaseApp.getInstance(), dbId)
            } else {
                FirebaseFirestore.getInstance()
            }
        } catch (_: Exception) {
            null
        }
    )

    private val auth by lazy {
        try {
            Firebase.auth
        } catch (_: Exception) {
            null
        }
    }

    fun getCurrentUser(): FirebaseUser? = auth?.currentUser
    fun isUserSignedIn(): Boolean = auth?.currentUser != null

    suspend fun signInWithCredential(credential: AuthCredential): FirebaseUser? {
        val a = auth ?: return null
        val result = a.signInWithCredential(credential).await()
        return result.user
    }

    /** Asks for the same account again. Another Google account is refused, so only the owner can be deleted. */
    suspend fun reauthenticate(credential: AuthCredential) { auth?.currentUser?.reauthenticate(credential)?.await() }

    fun signOut() {
        auth?.signOut()
    }

    fun observeGlobalLeaderboard(languageId: String? = null): Flow<List<LeaderboardEntry>> {
        val fs = firestore ?: return flowOf(emptyList())
        val all: Query = fs.collection("leaderboard")
        // Each language has its own top 100. This needs the index in firestore.indexes.json.
        val query = (if (languageId == null || languageId == "all") all else all.whereEqualTo("selectedLanguageId", languageId))
            .orderBy("totalXp", Query.Direction.DESCENDING)
            .limit(100)

        return query.snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    try {
                        val userId = doc.getString("userId") ?: doc.id
                        val displayName = doc.getString("displayName") ?: "Horn Scholar"
                        val photoUrl = doc.getString("photoUrl")
                        val langId = doc.getString("selectedLanguageId") ?: "amharic"
                        val langName = doc.getString("languageName") ?: "Amharic"
                        val langFlag = doc.getString("languageFlag") ?: "🇪🇹"
                        val totalXp = (doc.get("totalXp") as? Number)?.toInt() ?: 0
                        val streakDays = (doc.get("streakDays") as? Number)?.toInt() ?: 0
                        val wordsMastered = (doc.get("wordsMastered") as? Number)?.toInt() ?: 0
                        val updatedAt = doc.getTimestamp("updatedAt")

                        LeaderboardEntry(
                            userId = userId,
                            displayName = displayName,
                            photoUrl = photoUrl,
                            selectedLanguageId = langId,
                            languageName = langName,
                            languageFlag = langFlag,
                            totalXp = totalXp,
                            streakDays = streakDays,
                            wordsMastered = wordsMastered,
                            updatedAt = updatedAt
                        )
                    } catch (e: Exception) {
                        null
                    }
                }
            }
            .catch { e ->
                if (e is Exception) {
                    handleFirestoreError(e, OperationType.LIST, "leaderboard")
                }
                emit(emptyList())
            }
    }

    /** Deletes the published score first, because the rules only let a signed-in owner do it, then the account. */
    suspend fun deleteAccount() {
        val user = auth?.currentUser ?: return
        firestore?.collection("leaderboard")?.document(user.uid)?.delete()?.await()
        user.delete().await()
        auth?.signOut()
    }

    suspend fun publishUserScore(entry: LeaderboardEntry) {
        val fs = firestore ?: return
        val uid = auth?.currentUser?.uid ?: return
        val docRef = fs.collection("leaderboard").document(uid)
        val data = hashMapOf<String, Any>(
            "userId" to uid,
            "displayName" to entry.displayName.ifBlank { "Horn Scholar" },
            "selectedLanguageId" to entry.selectedLanguageId,
            "languageName" to entry.languageName,
            "languageFlag" to entry.languageFlag,
            "totalXp" to entry.totalXp,
            "streakDays" to entry.streakDays,
            "wordsMastered" to entry.wordsMastered,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (entry.photoUrl != null) {
            data["photoUrl"] = entry.photoUrl
        }

        try {
            // Offline, Firestore would wait for ever.
            withTimeoutOrNull(15_000) { docRef.set(data).await(); true } ?: throw java.io.IOException("No connection")
        } catch (e: kotlinx.coroutines.CancellationException) { throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            throw e
        }
    }
}
