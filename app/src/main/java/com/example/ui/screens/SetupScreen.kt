package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.data.models.HornLanguage
import com.example.i18n.stringsFor
import com.example.ui.components.WovenBand

/** First run, and later "change languages". Its own text switches to whichever language is picked. */
@Composable
fun SetupScreen(
    initialNative: HornLanguage, initialTarget: HornLanguage, initialMinutes: Int, canCancel: Boolean,
    onCancel: () -> Unit, onDone: (HornLanguage, HornLanguage, Int) -> Unit
) {
    var native by rememberSaveable { mutableStateOf(initialNative) }
    var target by rememberSaveable { mutableStateOf(if (initialTarget != initialNative) initialTarget else HornLanguage.entries.first { it != initialNative }) }
    var minutes by rememberSaveable { mutableIntStateOf(initialMinutes) }
    val s = stringsFor(native.id)
    // Ge'ez is a classical language nobody grows up speaking, so it is offered only as a course.
    val natives = HornLanguage.entries.filter { it != HornLanguage.GEEZ }

    Scaffold(bottomBar = {
        Column(Modifier.navigationBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp)) {
            Button({ onDone(native, target, minutes) }, Modifier.fillMaxWidth().height(54.dp).testTag("setup_done"), shape = RoundedCornerShape(16.dp)) {
                Text(s.start, style = MaterialTheme.typography.titleMedium)
            }
            if (canCancel) TextButton(onCancel, Modifier.align(Alignment.CenterHorizontally)) { Text(s.cancel) }
        }
    }) { pad ->
        Column(Modifier.padding(pad).fillMaxSize().verticalScroll(rememberScrollState())) {
            WovenBand(MaterialTheme.colorScheme.primary, Modifier.padding(top = 8.dp))
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("HornLearn", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
                Text(s.iSpeak, style = MaterialTheme.typography.titleLarge)
                Choices(natives, native) { picked ->
                    native = picked
                    if (target == picked) target = HornLanguage.entries.first { it != picked }
                }
                Spacer(Modifier.height(4.dp))
                Text(s.iLearn, style = MaterialTheme.typography.titleLarge)
                Choices(HornLanguage.entries.filter { it != native }, target) { target = it }
                Text(com.example.i18n.Variety.of(target.id, native.id), Modifier.testTag("variety"), MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(4.dp))
                Text("${s.dailyTime} (${s.minutes})", style = MaterialTheme.typography.titleLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(5, 10, 15, 20).forEach { m ->
                        Pick(minutes == m, { minutes = m }, Modifier.weight(1f)) { Text("$m", Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center, maxLines = 1, style = MaterialTheme.typography.labelLarge) }
                    }
                }
            }
        }
    }
}

@Composable
private fun Choices(options: List<HornLanguage>, selected: HornLanguage, onPick: (HornLanguage) -> Unit) {
    options.chunked(2).forEach { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            row.forEach { l ->
                Pick(l == selected, { onPick(l) }, Modifier.weight(1f)) {
                    Text(l.flagEmoji, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.width(8.dp))
                    Text(l.nativeName, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                }
            }
            if (row.size == 1) Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun Pick(selected: Boolean, onClick: () -> Unit, modifier: Modifier, content: @Composable RowScope.() -> Unit) {
    val c = MaterialTheme.colorScheme
    Surface(
        modifier.clip(RoundedCornerShape(14.dp)).selectable(selected, role = Role.RadioButton, onClick = onClick),
        shape = RoundedCornerShape(14.dp), color = if (selected) c.primaryContainer else c.surface,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) c.primary else c.outline)
    ) {
        Row(Modifier.heightIn(min = 54.dp).padding(horizontal = 12.dp), Arrangement.Start, Alignment.CenterVertically, content)
    }
}
