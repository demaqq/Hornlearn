package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.HornLanguage
import com.example.data.models.ScriptType
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageSelectScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()
    val nativeLanguage by viewModel.nativeLanguage.collectAsState()
    var selectedTab by remember { mutableStateOf(0) } // 0: Target Course, 1: Native Tongue

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Language Configuration",
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp
                        )
                        Text(
                            text = "Dual-Language Learning Track",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Mode Selector Tabs (Target Course vs Native Tongue)
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(4.dp)) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selectedTab == 0) HornEmerald else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedTab = 0 }
                                .testTag("tab_learning_target")
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "🎯 I'm Learning",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (selectedTab == 0) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selectedTab == 1) HornEmerald else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedTab = 1 }
                                .testTag("tab_native_tongue")
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "🗣️ My Native Tongue",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (selectedTab == 1) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Summary Card
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = HornEmerald.copy(alpha = 0.08f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, HornEmerald.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(if (selectedTab == 0) "🎯" else "🗣️", fontSize = 28.sp)
                        Column {
                            Text(
                                text = if (selectedTab == 0)
                                    "Currently Learning: ${selectedLanguage.nativeName} (${selectedLanguage.flagEmoji})"
                                else
                                    "Your Native Tongue: ${nativeLanguage.nativeName} (${nativeLanguage.flagEmoji})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = HornEmeraldDark
                            )
                            Text(
                                text = if (selectedTab == 0)
                                    "Select which language you want to study. All exercises will be translated into your native tongue."
                                else
                                    "Select the language you speak. All lessons, examples, and option translations will be in this language.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            items(HornLanguage.entries) { language ->
                val isSelected = if (selectedTab == 0) (language == selectedLanguage) else (language == nativeLanguage)
                LanguageCard(
                    language = language,
                    isSelected = isSelected,
                    badgeLabel = if (selectedTab == 0) "ACTIVE COURSE" else "NATIVE TONGUE",
                    onSelect = {
                        if (selectedTab == 0) {
                            viewModel.selectLanguage(language)
                        } else {
                            viewModel.selectNativeLanguage(language)
                        }
                        onBack()
                    },
                    onSpeakGreeting = {
                        val greeting = when (language) {
                            HornLanguage.AMHARIC -> "ሰላም" to "Selam"
                            HornLanguage.GEEZ -> "ሰላም ለከ" to "Sälam läkä"
                            HornLanguage.OROMIFA -> "Nagaa" to "Na-gaa"
                            HornLanguage.TIGRINYA -> "ሰላም" to "Sälam"
                            HornLanguage.SOMALI -> "Iska warran" to "Iska warran"
                            HornLanguage.ENGLISH -> "Hello" to "Hello"
                        }
                        viewModel.speakText(greeting.first, greeting.second)
                    }
                )
            }
        }
    }
}

@Composable
private fun LanguageCard(
    language: HornLanguage,
    isSelected: Boolean,
    badgeLabel: String = "ACTIVE",
    onSelect: () -> Unit,
    onSpeakGreeting: () -> Unit
) {
    val brandColor = Color(language.primaryColorHex)

    val linguisticFamily = when (language) {
        HornLanguage.AMHARIC -> "South Ethio-Semitic • Ethiopic Script (Fidel)"
        HornLanguage.GEEZ -> "Classical Semitic • Mother of Ethiopic Script"
        HornLanguage.OROMIFA -> "Lowland East Cushitic • Qubee Latin Script"
        HornLanguage.TIGRINYA -> "North Ethio-Semitic • Ethiopic Script (Fidel)"
        HornLanguage.SOMALI -> "Lowland East Cushitic • Somali Latin Script"
        HornLanguage.ENGLISH -> "Indo-European • Latin Script"
    }

    val regionInfo = when (language) {
        HornLanguage.AMHARIC -> "35M+ speakers • Ethiopia & Global Diaspora"
        HornLanguage.GEEZ -> "Classical Liturgical • Ethiopian & Eritrean Manuscripts"
        HornLanguage.OROMIFA -> "40M+ speakers • Oromia, Ethiopia & Kenya"
        HornLanguage.TIGRINYA -> "10M+ speakers • Eritrea & Tigray, Ethiopia"
        HornLanguage.SOMALI -> "20M+ speakers • Somalia, Somaliland, Djibouti, Ogaden"
        HornLanguage.ENGLISH -> "1.5B+ speakers • Global Lingua Franca"
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { onSelect() }
            .testTag("lang_card_${language.id}"),
        color = if (isSelected) brandColor.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
        shadowElevation = if (isSelected) 4.dp else 1.5.dp,
        border = androidx.compose.foundation.BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) brandColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = brandColor.copy(alpha = 0.15f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(language.flagEmoji, fontSize = 26.sp)
                        }
                    }

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = language.englishName,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (isSelected) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = brandColor
                                ) {
                                    Text(
                                        text = badgeLabel,
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = language.nativeName,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = brandColor
                        )
                    }
                }

                IconButton(
                    onClick = onSpeakGreeting,
                    modifier = Modifier.testTag("audio_sample_${language.id}")
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Listen to Greeting",
                        tint = brandColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ) {
                Text(
                    text = linguisticFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = language.description,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "📍 $regionInfo",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
