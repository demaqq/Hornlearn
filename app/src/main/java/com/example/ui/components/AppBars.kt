package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.models.HornLanguage
import com.example.data.models.UserProgress
import com.example.i18n.LocalStrings
import com.example.ui.navigation.ScreenRoute
import com.example.ui.theme.GemBlue
import com.example.ui.theme.StreakFlame

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseBar(progress: UserProgress, language: HornLanguage, native: HornLanguage, onSelect: (HornLanguage) -> Unit) {
    val s = LocalStrings.current
    val c = MaterialTheme.colorScheme
    var open by remember { mutableStateOf(false) }
    TopAppBar(
        title = {
            Row(
                Modifier.clip(RoundedCornerShape(12.dp)).clickable { open = true }.testTag("course_switcher")
                    .heightIn(min = 48.dp).padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(language.flagEmoji, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.width(8.dp))
                Text(language.nativeName, Modifier.weight(1f, fill = false), maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleMedium)
                Icon(Icons.Default.ArrowDropDown, contentDescription = s.iLearn)
            }
            DropdownMenu(open, { open = false }) {
                HornLanguage.entries.filter { it != native }.forEach { l ->
                    DropdownMenuItem(
                        text = { Text(l.nativeName, style = MaterialTheme.typography.bodyLarge) },
                        leadingIcon = { Text(l.flagEmoji) },
                        trailingIcon = { if (l == language) Icon(Icons.Default.Check, null, tint = c.primary) },
                        onClick = { open = false; onSelect(l) }
                    )
                }
            }
        },
        actions = {
            Icon(Icons.Default.LocalFireDepartment, s.streak, tint = if (progress.streakDays > 0) StreakFlame else c.onSurfaceVariant)
            Text("${progress.streakDays}", Modifier.padding(start = 2.dp, end = 14.dp), style = MaterialTheme.typography.titleSmall)
            Icon(Icons.Default.Diamond, null, Modifier.size(20.dp), GemBlue)
            Text("${progress.gems}", Modifier.padding(start = 4.dp, end = 16.dp), style = MaterialTheme.typography.titleSmall)
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = c.background)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackBar(title: String, onBack: () -> Unit) {
    TopAppBar(
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        navigationIcon = { IconButton(onBack, Modifier.testTag("back")) { Icon(Icons.AutoMirrored.Filled.ArrowBack, LocalStrings.current.back) } },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
    )
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

@Composable
fun BottomTabs(currentRoute: String?, due: Int, onNavigate: (String) -> Unit) {
    val s = LocalStrings.current
    val c = MaterialTheme.colorScheme
    val tabs = listOf(
        Tab(ScreenRoute.Home.route, s.learn, Icons.Default.School),
        Tab(ScreenRoute.Practice.route, s.practice, Icons.Default.FitnessCenter),
        Tab(ScreenRoute.Dictionary.route, s.dictionary, Icons.AutoMirrored.Filled.MenuBook),
        Tab(ScreenRoute.Profile.route, s.profile, Icons.Default.Person)
    )
    NavigationBar(containerColor = c.surface, tonalElevation = 0.dp) {
        tabs.forEach { t ->
            NavigationBarItem(
                selected = currentRoute == t.route,
                onClick = { if (currentRoute != t.route) onNavigate(t.route) },
                icon = {
                    BadgedBox({ if (t.route == ScreenRoute.Practice.route && due > 0) Badge { Text("$due") } }) { Icon(t.icon, null) }
                },
                label = { Text(t.label, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelMedium) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = c.primary, selectedTextColor = c.primary, indicatorColor = c.primary.copy(alpha = .14f)
                ),
                modifier = Modifier.testTag("tab_${t.route}")
            )
        }
    }
}
