package com.example.ui.screens

import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.selection.toggleable
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.entities.BadgeEntity
import com.example.data.models.HornLanguage
import com.example.data.models.UserProgress
import com.example.data.repository.ProgressRepository
import com.example.i18n.LocalStrings
import com.example.ui.viewmodel.WordStats

@Composable
fun ProfileScreen(
    progress: UserProgress, stats: WordStats, badges: List<BadgeEntity>, native: HornLanguage, target: HornLanguage, themeMode: String, reminderOn: Boolean,
    showDoubling: Boolean, onDoubling: (Boolean) -> Unit, tigrinyaPha: Boolean, onTigrinyaPha: (Boolean) -> Unit,
    onReminder: (Boolean) -> Unit, onStudio: () -> Unit,
    onLanguages: () -> Unit, onTheme: (String) -> Unit, onMinutes: (Int) -> Unit, onBuyFreeze: () -> Unit, onClaim: (String) -> Unit
) {
    val s = LocalStrings.current
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), Arrangement.spacedBy(14.dp)) {
        listOf(
            listOf(s.streak to progress.streakDays, "XP" to progress.totalXp),
            listOf(s.wordsMet to stats.met, s.wordsStrong to stats.strong)
        ).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { (label, value) ->
                    Surface(Modifier.weight(1f), RoundedCornerShape(18.dp), c.surface) {
                        Column(Modifier.padding(16.dp)) {
                            Text("$value", style = MaterialTheme.typography.headlineMedium)
                            Text(label, color = c.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
        ActionRow(Icons.Default.Language, s.languages, "${native.nativeName} → ${target.nativeName}", onLanguages, "change_languages")
        ActionRow(Icons.Default.Mic, s.studio, s.studioInfo, onStudio, "open_studio")

        Section(s.freezes) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                repeat(ProgressRepository.MAX_FREEZES) {
                    Icon(Icons.Default.AcUnit, null, tint = if (it < progress.streakFreezeCount) c.tertiary else c.outline)
                    Spacer(Modifier.width(6.dp))
                }
            }
            Text(s.freezeInfo, color = c.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            if (progress.streakFreezeCount < ProgressRepository.MAX_FREEZES)
                FilledTonalButton(onBuyFreeze, enabled = progress.gems >= ProgressRepository.FREEZE_COST) { Text(s.getFreeze) }
        }
        Section(s.dailyTime) { Options(listOf(5, 10, 15, 20).map { it.toString() to "$it ${s.minutes}" }, progress.dailyGoalMinutes.toString()) { onMinutes(it.toInt()) }
            val askNotify = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { onReminder(it) }
            val remind = { on: Boolean -> if (on && Build.VERSION.SDK_INT >= 33) askNotify.launch(Manifest.permission.POST_NOTIFICATIONS) else onReminder(on) }
            Row(Modifier.toggleable(reminderOn, role = Role.Switch, onValueChange = remind).testTag("reminder_switch"), verticalAlignment = Alignment.CenterVertically) {
                Text(s.reminder, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                Switch(reminderOn, null, colors = visibleWhenOff())
            }
        }
        if (target == HornLanguage.AMHARIC) Section(s.readingAid) {
            Row(Modifier.toggleable(showDoubling, role = Role.Switch, onValueChange = onDoubling).testTag("doubling_switch"), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(s.doubling, style = MaterialTheme.typography.bodyLarge)
                    Text("ገና  ${if (showDoubling) "gäna / gänna" else "gäna"}", color = c.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                }
                Switch(showDoubling, null, colors = visibleWhenOff())
            }
        }
        if (target == HornLanguage.TIGRINYA || native == HornLanguage.TIGRINYA) Section(s.tsade) {
            Options(listOf("false" to "ጸ  ጸሓይ", "true" to "ፀ  ፀሓይ"), tigrinyaPha.toString()) { onTigrinyaPha(it == "true") }
        }
        Section(s.theme) { Options(listOf("system" to s.system, "light" to s.light, "dark" to s.dark), themeMode, onTheme) }

        Section(s.badges) {
            badges.forEach { b ->
                val ready = !b.isUnlocked && b.currentProgress >= b.requiredCount
                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(b.iconEmoji, style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f), Arrangement.spacedBy(4.dp)) {
                        Text(if (native == HornLanguage.AMHARIC) b.titleNative else b.title, style = MaterialTheme.typography.titleSmall)
                        Text(b.description, color = c.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        if (!b.isUnlocked) LinearProgressIndicator({ b.currentProgress.toFloat() / b.requiredCount }, Modifier.fillMaxWidth())
                    }
                    Spacer(Modifier.width(12.dp))
                    when {
                        b.isUnlocked -> Icon(Icons.Default.CheckCircle, s.done, tint = c.primary)
                        ready -> Button({ onClaim(b.id) }, Modifier.testTag("claim_${b.id}")) { Text("+${b.xpReward}") }
                        else -> Text("${b.currentProgress}/${b.requiredCount}", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
        val links = androidx.compose.ui.platform.LocalUriHandler.current
        val policy = androidx.compose.ui.res.stringResource(com.example.R.string.privacy_url)
        Section(s.privacy) { TextButton({ runCatching { links.openUri(policy) } }, Modifier.testTag("privacy")) { Text(s.privacy) } }
        Section(s.sources) { Text(s.sourcesInfo, color = c.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium) }
    }
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxWidth().padding(16.dp), Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Options(options: List<Pair<String, String>>, selected: String, onPick: (String) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { (id, label) -> FilterChip(id == selected, { onPick(id) }, { Text(label) }) }
    }
}

@Composable
private fun visibleWhenOff() = MaterialTheme.colorScheme.onSurfaceVariant.let { SwitchDefaults.colors(uncheckedBorderColor = it, uncheckedThumbColor = it) }
