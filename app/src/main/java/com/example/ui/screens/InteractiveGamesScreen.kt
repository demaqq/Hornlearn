package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.GameType
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.delay

@Composable
fun InteractiveGamesScreen(
    viewModel: MainViewModel,
    onNavigateToFlashcards: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var activeGame by remember { mutableStateOf<String?>(null) }

    if (activeGame != null) {
        BackHandler { activeGame = null }
    }

    when (activeGame) {
        "flashcards" -> SwipeFlashcardsScreen(viewModel, onBack = { activeGame = null })
        "fidel_master" -> FidelMasterGameScreen(viewModel, onBack = { activeGame = null })
        "word_blitz" -> WordBlitzGameScreen(viewModel, onBack = { activeGame = null })
        "memory_pairs" -> MemoryPairsGameScreen(viewModel, onBack = { activeGame = null })
        "sentence_builder" -> SentenceBuilderGameScreen(viewModel, onBack = { activeGame = null })
        else -> GamesHubList(viewModel, onLaunchGame = { activeGame = it }, modifier = modifier)
    }
}

@Composable
private fun GamesHubList(
    viewModel: MainViewModel,
    onLaunchGame: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val progress by viewModel.userProgress.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "🎮 Interactive Language Games",
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Challenge your speed, memory, script recognition, and grammar!",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Game Card: Spaced Repetition Flashcards (Featured)
        item {
            GameLauncherCard(
                title = "🃏 Spaced Repetition Flashcards",
                description = "Swipe right to master, swipe left to review. Smart SRS algorithm dynamically re-queues tricky words with native audio pronunciation!",
                highScore = progress.wordsLearnedCount,
                scoreLabel = "Words Mastered",
                cardColor = HornEmerald,
                tag = "game_flashcards",
                onClick = { onLaunchGame("flashcards") }
            )
        }

        // Game Card 1: Fidel Master
        item {
            GameLauncherCard(
                title = "🔤 Fidel Master (Script Speed Match)",
                description = "Rapidly identify Ethiopic Fidel characters and their 7 vowel orders against a 30-second timer!",
                highScore = progress.fidelMasterHighScore,
                cardColor = HornEmerald,
                tag = "game_fidel_master",
                onClick = { onLaunchGame("fidel_master") }
            )
        }

        // Game Card 2: Word Blitz
        item {
            GameLauncherCard(
                title = "⚡ Word Blitz",
                description = "Speed quiz: translate as many Horn language words as possible in 30 seconds!",
                highScore = progress.wordBlitzHighScore,
                cardColor = HornTeal,
                tag = "game_word_blitz",
                onClick = { onLaunchGame("word_blitz") }
            )
        }

        // Game Card 3: Memory Pairs
        item {
            GameLauncherCard(
                title = "🃏 Memory Pairs",
                description = "Flip cards and match Horn vocabulary words with their cross-language translations.",
                highScore = progress.memoryPairsHighScore,
                cardColor = HornPurple,
                tag = "game_memory_pairs",
                onClick = { onLaunchGame("memory_pairs") }
            )
        }

        // Game Card 4: Sentence Builder
        item {
            GameLauncherCard(
                title = "🧩 Sentence Builder Puzzle",
                description = "Reorder scrambled words into grammatically correct Amharic, Oromifa, or Somali sentences.",
                highScore = progress.totalXp,
                scoreLabel = "XP Earned",
                cardColor = HornGold,
                tag = "game_sentence_builder",
                onClick = { onLaunchGame("sentence_builder") }
            )
        }
    }
}

@Composable
private fun GameLauncherCard(
    title: String,
    description: String,
    highScore: Int,
    scoreLabel: String = "High Score",
    cardColor: Color,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .testTag(tag),
        color = cardColor.copy(alpha = 0.1f),
        border = androidx.compose.foundation.BorderStroke(1.dp, cardColor.copy(alpha = 0.35f)),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = cardColor
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = cardColor.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "🏆 $scoreLabel: $highScore pts",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = cardColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = cardColor
            ) {
                Text(
                    text = "PLAY",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}

// --- GAME 1: FIDEL MASTER SPEED MATCH ---
@Composable
private fun FidelMasterGameScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val fidelList = viewModel.fidelCharacters
    var score by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(30) }
    var isGameOver by remember { mutableStateOf(false) }

    var currentBase by remember { mutableStateOf(fidelList.random()) }
    var targetVowelOrder by remember { mutableStateOf(currentBase.series.random()) }
    var options by remember { mutableStateOf(generateFidelOptions(targetVowelOrder, fidelList)) }

    LaunchedEffect(isGameOver) {
        if (!isGameOver) {
            score = 0
            timeLeft = 30
            while (timeLeft > 0) {
                delay(1000L)
                timeLeft--
            }
            isGameOver = true
            viewModel.updateGameHighScore(GameType.FIDEL_MATCHER, score)
        }
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text("🔤 Fidel Master", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("⏳ ${timeLeft}s", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = HornCrimson)
            }
        }
    ) { innerPadding ->
        if (isGameOver) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("⏰ Time's Up!", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Text("Your Final Score: $score points", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = HornEmerald)
                    Button(
                        onClick = { isGameOver = false },
                        colors = ButtonDefaults.buttonColors(containerColor = HornEmerald),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("PLAY AGAIN")
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Score: $score", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = HornEmerald)
                    Text("Order #${targetVowelOrder.orderIndex}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                Surface(
                    modifier = Modifier
                        .size(130.dp)
                        .clip(CircleShape),
                    color = HornEmerald.copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(3.dp, HornEmerald)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = targetVowelOrder.glyph,
                                fontSize = 44.sp,
                                fontWeight = FontWeight.Bold,
                                color = HornEmerald
                            )
                            Text(
                                text = "[ ${targetVowelOrder.phonetic} ]",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Text(
                    text = "Select the correct sample word / meaning for '${targetVowelOrder.glyph}':",
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Medium
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    options.forEach { optionText ->
                        Button(
                            onClick = {
                                if (optionText == "${targetVowelOrder.sampleWord} (${targetVowelOrder.sampleMeaning})") {
                                    score += 10
                                }
                                currentBase = fidelList.random()
                                targetVowelOrder = currentBase.series.random()
                                options = generateFidelOptions(targetVowelOrder, fidelList)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Text(optionText, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

private fun generateFidelOptions(correct: com.example.data.models.FidelVowelOrder, all: List<com.example.data.models.FidelCharacter>): List<String> {
    val correctOpt = "${correct.sampleWord} (${correct.sampleMeaning})"
    val wrongOpt1 = "ሀገር (Country)"
    val wrongOpt2 = "ሰላም (Peace)"
    val wrongOpt3 = "መጽሐፍ (Book)"

    val options = mutableSetOf(correctOpt, wrongOpt1, wrongOpt2, wrongOpt3)
    return options.shuffled()
}

// --- GAME 2: WORD BLITZ ---
@Composable
private fun WordBlitzGameScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val dictEntries = viewModel.dictionaryEntries.collectAsState().value
    var score by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(30) }
    var isGameOver by remember { mutableStateOf(false) }

    var currentEntry by remember { mutableStateOf(dictEntries.random()) }
    var options by remember { mutableStateOf(dictEntries.shuffled().take(4).map { it.englishWord }) }

    LaunchedEffect(isGameOver) {
        if (!isGameOver) {
            score = 0
            timeLeft = 30
            while (timeLeft > 0) {
                delay(1000L)
                timeLeft--
            }
            isGameOver = true
            viewModel.updateGameHighScore(GameType.WORD_BLITZ, score)
        }
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text("⚡ Word Blitz", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("⏳ ${timeLeft}s", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = HornCrimson)
            }
        }
    ) { innerPadding ->
        if (isGameOver) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("⏰ Time's Up!", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Text("Blitz Score: $score points", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = HornTeal)
                    Button(
                        onClick = { isGameOver = false },
                        colors = ButtonDefaults.buttonColors(containerColor = HornTeal),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("TRY AGAIN")
                    }
                }
            }
        } else {
            val sampleNative = currentEntry.translations.values.firstOrNull()?.nativeText ?: ""
            val samplePhonetic = currentEntry.translations.values.firstOrNull()?.phonetic ?: ""

            Column(
                modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Score: $score", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = HornTeal)

                Surface(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)),
                    color = HornTeal.copy(alpha = 0.15f)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(sampleNative, fontSize = 36.sp, fontWeight = FontWeight.Bold, color = HornTeal)
                        Text("[ $samplePhonetic ]", fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    options.forEach { opt ->
                        Button(
                            onClick = {
                                if (opt == currentEntry.englishWord) score += 15
                                currentEntry = dictEntries.random()
                                val newOpts = (dictEntries.shuffled().take(3).map { it.englishWord } + currentEntry.englishWord).shuffled()
                                options = newOpts
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text(opt, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }
                }
            }
        }
    }
}

// --- GAME 3: MEMORY PAIRS ---
@Composable
private fun MemoryPairsGameScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    var score by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text("🃏 Memory Pairs", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Score: $score", fontWeight = FontWeight.Bold, color = HornPurple)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Match native Horn words with English meanings!", fontSize = 13.sp)

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val samplePairs = listOf(
                    "ሰላም" to "Peace / Hello",
                    "ቡና" to "Coffee",
                    "Nagaa" to "Peace (Oromifa)",
                    "Mahadsanid" to "Thank you (Somali)",
                    "ውሃ" to "Water",
                    "Kitaaba" to "Book (Oromifa)"
                )

                items(samplePairs) { (native, english) ->
                    var isFlipped by remember { mutableStateOf(false) }

                    Surface(
                        modifier = Modifier
                            .height(100.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                isFlipped = !isFlipped
                                if (isFlipped) score += 5
                            },
                        color = if (isFlipped) HornPurple.copy(alpha = 0.15f) else HornPurple,
                        shadowElevation = 3.dp
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                            if (isFlipped) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(native, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = HornPurple)
                                    Text("= $english", fontSize = 12.sp, textAlign = TextAlign.Center)
                                }
                            } else {
                                Text("❓ FLIP", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- GAME 4: SENTENCE BUILDER PUZZLE ---
@Composable
private fun SentenceBuilderGameScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    var constructedWords by remember { mutableStateOf(mutableStateListOf<String>()) }
    val correctSentence = listOf("ሰላም", "እንዴት", "ነህ?")

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text("🧩 Sentence Builder", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                IconButton(onClick = { constructedWords.clear() }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text("Assemble the Amharic sentence for: 'Hello, how are you?'", fontWeight = FontWeight.Bold)

            // Sentence Workspace
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .clip(RoundedCornerShape(16.dp)),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    constructedWords.forEach { word ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = HornGold
                        ) {
                            Text(
                                text = word,
                                fontWeight = FontWeight.Bold,
                                color = TextDark,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Word Pool
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("ነህ?", "ሰላም", "እንዴት").forEach { word ->
                    val isUsed = constructedWords.contains(word)
                    Button(
                        onClick = { if (!isUsed) constructedWords.add(word) },
                        enabled = !isUsed,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = HornEmerald)
                    ) {
                        Text(word)
                    }
                }
            }

            if (constructedWords.toList() == correctSentence) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CorrectBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "🎉 Perfect Sentence Assembled! +20 XP",
                        color = HornEmeraldDark,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}
