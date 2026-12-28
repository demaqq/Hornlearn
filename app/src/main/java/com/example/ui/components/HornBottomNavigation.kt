package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.navigation.ScreenRoute
import com.example.ui.theme.HornEmerald

data class NavItem(
    val route: String,
    val title: String,
    val icon: ImageVector,
    val tag: String
)

val navItems = listOf(
    NavItem(ScreenRoute.Home.route, "Learn", Icons.Default.School, "nav_learn"),
    NavItem(ScreenRoute.Leaderboard.route, "Rankings", Icons.Default.EmojiEvents, "nav_leaderboard"),
    NavItem(ScreenRoute.Games.route, "Games", Icons.Default.SportsEsports, "nav_games"),
    NavItem(ScreenRoute.Dictionary.route, "Dictionary", Icons.AutoMirrored.Filled.MenuBook, "nav_dictionary"),
    NavItem(ScreenRoute.Profile.route, "Profile", Icons.Default.Person, "nav_profile")
)

@Composable
fun HornBottomNavigation(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        shadowElevation = 4.dp
    ) {
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp
        ) {
            navItems.forEach { item ->
                val isSelected = currentRoute == item.route ||
                    (item.route == ScreenRoute.Home.route && currentRoute?.startsWith("quiz") == true)

                NavigationBarItem(
                    selected = isSelected,
                    onClick = {
                        if (currentRoute != item.route) {
                            onNavigate(item.route)
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.title,
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = {
                        Text(
                            text = item.title,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = HornEmerald,
                        selectedTextColor = HornEmerald,
                        indicatorColor = HornEmerald.copy(alpha = 0.15f)
                    ),
                    modifier = Modifier.testTag(item.tag)
                )
            }
        }
    }
}
