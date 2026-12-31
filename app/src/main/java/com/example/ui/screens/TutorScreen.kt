package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.ai.TutorState
import com.example.i18n.LocalStrings
import com.example.ui.components.BackBar

@Composable
fun TutorScreen(state: TutorState, isSetUp: Boolean, onAsk: (String) -> Unit, onBack: () -> Unit) {
    val s = LocalStrings.current
    val c = MaterialTheme.colorScheme
    var draft by rememberSaveable { mutableStateOf("") }
    val list = rememberLazyListState()
    LaunchedEffect(state.messages.size, state.thinking) { list.animateScrollToItem(state.messages.size + 1) }
    fun send() { if (draft.isNotBlank() && !state.thinking) { onAsk(draft); draft = "" } }
    Column(Modifier.fillMaxSize().imePadding()) {
        BackBar(s.tutor, onBack)
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), list, PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { Bubble(if (isSetUp) s.tutorHello else s.tutorNotSet, false) }
            items(state.messages) { Bubble(it.text, it.fromLearner) }
            item {
                if (state.thinking) CircularProgressIndicator(Modifier.padding(12.dp).size(26.dp), strokeWidth = 3.dp)
                if (state.failed) Text(s.tutorOff, color = c.error, style = MaterialTheme.typography.bodyMedium)
            }
        }
        if (isSetUp) Row(Modifier.navigationBarsPadding().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                draft, { draft = it.take(1000) }, Modifier.weight(1f).testTag("tutor_input"), placeholder = { Text(s.tutorAsk) }, maxLines = 4,
                shape = RoundedCornerShape(24.dp), keyboardOptions = KeyboardOptions(KeyboardCapitalization.Sentences, imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { send() })
            )
            Spacer(Modifier.width(8.dp))
            FilledIconButton(::send, Modifier.size(52.dp), enabled = draft.isNotBlank() && !state.thinking) { Icon(Icons.AutoMirrored.Filled.Send, s.send) }
        }
    }
}

@Composable
private fun Bubble(text: String, mine: Boolean) {
    val c = MaterialTheme.colorScheme
    Box(Modifier.fillMaxWidth(), if (mine) Alignment.CenterEnd else Alignment.CenterStart) {
        Surface(Modifier.widthIn(max = 320.dp), RoundedCornerShape(18.dp), if (mine) c.primary else c.surface) {
            SelectionContainer { Text(text, Modifier.padding(16.dp, 12.dp), if (mine) c.onPrimary else c.onSurface, style = MaterialTheme.typography.bodyLarge) }
        }
    }
}
