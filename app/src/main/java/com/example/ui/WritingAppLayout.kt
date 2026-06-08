package com.example.ui

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.SavedDocument
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WritingAppLayout(viewModel: WritingViewModel) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedDoc by viewModel.selectedDocument.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = {
            NavigationBar(
                modifier = Modifier.navigationBarsPadding(),
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0 && selectedDoc == null,
                    onClick = { 
                        selectedTab = 0 
                        viewModel.selectDocument(null)
                    },
                    icon = { Icon(Icons.Default.Edit, contentDescription = "Create") },
                    label = { Text("ರಚಿಸಿ / Create") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 1 || selectedDoc != null,
                    onClick = { 
                        selectedTab = 1 
                        viewModel.selectDocument(null)
                    },
                    icon = { Icon(Icons.Default.List, contentDescription = "History") },
                    label = { Text("ಬರಹಗಳು / History") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 2 && selectedDoc == null,
                    onClick = { 
                        selectedTab = 2 
                        viewModel.selectDocument(null)
                    },
                    icon = { Icon(Icons.Default.Info, contentDescription = "About") },
                    label = { Text("ಬಗ್ಗೆ / About") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            when {
                selectedDoc != null -> {
                    DocumentDetailScreen(
                        document = selectedDoc!!,
                        onBack = { viewModel.selectDocument(null) },
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                        onDelete = { 
                            viewModel.deleteDocument(it.id)
                            viewModel.selectDocument(null)
                        }
                    )
                }
                selectedTab == 0 -> {
                    CreateScreen(viewModel = viewModel, uiState = uiState)
                }
                selectedTab == 1 -> {
                    HistoryScreen(viewModel = viewModel)
                }
                selectedTab == 2 -> {
                    AboutScreen()
                }
            }
        }
    }
}

@Composable
fun CreateScreen(
    viewModel: WritingViewModel,
    uiState: UiState
) {
    val context = LocalContext.current
    val categories = listOf("Letter", "Essay", "Story", "Speech", "Homework", "Project", "Notes")
    val categoryNamesKn = mapOf(
        "Letter" to "ಪತ್ರಲೇಖನ (Letter)",
        "Essay" to "ಪ್ರಬಂಧ (Essay)",
        "Story" to "ಕಥೆ (Story)",
        "Speech" to "ಭಾಷಣ (Speech)",
        "Homework" to "ಮನೆಗೆಲಸ (Homework)",
        "Project" to "ಪ್ರಾಜೆಕ್ಟ್ (Project)",
        "Notes" to "ಟಿಪ್ಪಣಿ (Notes)"
    )

    val languages = listOf("Kannada", "English", "Hindi")
    val languageNamesKn = mapOf(
        "Kannada" to "ಕನ್ನಡ (Kannada)",
        "English" to "English",
        "Hindi" to "हिन्दी (Hindi)"
    )

    val currentCategory by viewModel.currentCategory.collectAsStateWithLifecycle()
    val currentLanguage by viewModel.currentLanguage.collectAsStateWithLifecycle()

    var showResultDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState) {
        if (uiState is UiState.Success || uiState is UiState.Error) {
            showResultDialog = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App header bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Writing AI / ಬರಹ ಸಹಾಯಕಿ",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                fontFamily = FontFamily.SansSerif
            )
        }

        // Language Select Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "ಭಾಷೆ ಆಯ್ಕೆಮಾಡಿ / Match Language:",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    languages.forEach { lang ->
                        val selected = lang == currentLanguage
                        InputChip(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chip_lang_$lang"),
                            selected = selected,
                            onClick = { viewModel.currentLanguage.value = lang },
                            label = { 
                                Text(
                                    languageNamesKn[lang] ?: lang, 
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                ) 
                            },
                            colors = InputChipDefaults.inputChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }
            }
        }

        // Category Selection
        Text(
            text = "ಯಾವ ಬರಹ ಬೇಕು? / Choose Task:",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        ScrollableTabRow(
            selectedTabIndex = categories.indexOf(currentCategory).coerceAtLeast(0),
            edgePadding = 0.dp,
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            categories.forEach { cat ->
                Tab(
                    selected = cat == currentCategory,
                    onClick = { viewModel.currentCategory.value = cat },
                    text = { 
                        Text(
                            text = categoryNamesKn[cat] ?: cat, 
                            fontSize = 13.sp, 
                            fontWeight = if (cat == currentCategory) FontWeight.Bold else FontWeight.Normal
                        ) 
                    },
                    modifier = Modifier.testTag("tab_cat_$cat")
                )
            }
        }

        // Dynamic category inputs form
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "${categoryNamesKn[currentCategory]} ವಿವರಗಳನ್ನು ಭರ್ತಿ ಮಾಡಿ / Provide Details:",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                // Render fields according to selection
                when (currentCategory) {
                    "Letter" -> {
                        val sender by viewModel.letterSender.collectAsStateWithLifecycle()
                        val recipient by viewModel.letterRecipient.collectAsStateWithLifecycle()
                        val subject by viewModel.letterSubject.collectAsStateWithLifecycle()
                        val points by viewModel.letterPoints.collectAsStateWithLifecycle()
                        val tone by viewModel.letterTone.collectAsStateWithLifecycle()

                        OutlinedTextField(
                            value = sender,
                            onValueChange = { viewModel.letterSender.value = it },
                            label = { Text("ಕಳುಹಿಸುವವರು / Sender (Optional)") },
                            modifier = Modifier.fillMaxWidth().testTag("letter_sender"),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = recipient,
                            onValueChange = { viewModel.letterRecipient.value = it },
                            label = { Text("ಸ್ವೀಕರಿಸುವವರು / Recipient (e.g. Class Teacher)") },
                            modifier = Modifier.fillMaxWidth().testTag("letter_recipient"),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = subject,
                            onValueChange = { viewModel.letterSubject.value = it },
                            label = { Text("ವಿಷಯ / Subject of Letter") },
                            modifier = Modifier.fillMaxWidth().testTag("letter_subject"),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = points,
                            onValueChange = { viewModel.letterPoints.value = it },
                            label = { Text("ಮುಖ್ಯ ಅಂಶಗಳು / Key Points (e.g., fever for 2 days)") },
                            modifier = Modifier.fillMaxWidth().height(100.dp).testTag("letter_points"),
                            maxLines = 4
                        )
                        // Tone selection
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text("ಶೈಲಿ / Tone:", fontSize = 14.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = tone == "Formal",
                                    onClick = { viewModel.letterTone.value = "Formal" }
                                )
                                Text("ಔಪಚಾರಿಕ (Formal)", fontSize = 13.sp)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = tone == "Personal",
                                    onClick = { viewModel.letterTone.value = "Personal" }
                                )
                                Text("ವೈಯಕ್ತಿಕ (Personal)", fontSize = 13.sp)
                            }
                        }
                    }
                    "Essay" -> {
                        val topic by viewModel.essayTopic.collectAsStateWithLifecycle()
                        val points by viewModel.essayPoints.collectAsStateWithLifecycle()
                        val length by viewModel.essayLength.collectAsStateWithLifecycle()

                        OutlinedTextField(
                            value = topic,
                            onValueChange = { viewModel.essayTopic.value = it },
                            label = { Text("ಪ್ರಬಂಧದ ವಿಷಯ / Essay Topic") },
                            modifier = Modifier.fillMaxWidth().testTag("essay_topic"),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = points,
                            onValueChange = { viewModel.essayPoints.value = it },
                            label = { Text("ಸೇರಿಸಬೇಕಾದ ಪ್ರಮುಖ ವಿಷಯಗಳು / Subtopics or points (Optional)") },
                            modifier = Modifier.fillMaxWidth().height(100.dp).testTag("essay_points"),
                            maxLines = 4
                        )
                        // Length selection
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("ಉದ್ದ / Size:", fontSize = 14.sp)
                            listOf("Short", "Medium", "Long").forEach { len ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(
                                        selected = length == len,
                                        onClick = { viewModel.essayLength.value = len }
                                    )
                                    val textKn = when (len) {
                                        "Short" -> "ಸಣ್ಣ"
                                        "Medium" -> "ಮಧ್ಯಮ"
                                        else -> "ದೊಡ್ಡ"
                                    }
                                    Text("$textKn ($len)", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                    "Story" -> {
                        val genre by viewModel.storyGenre.collectAsStateWithLifecycle()
                        val characters by viewModel.storyCharacters.collectAsStateWithLifecycle()
                        val plot by viewModel.storyPlot.collectAsStateWithLifecycle()

                        OutlinedTextField(
                            value = characters,
                            onValueChange = { viewModel.storyCharacters.value = it },
                            label = { Text("ಪಾತ್ರಗಳು / Characters (e.g. Rama, clever rabbit)") },
                            modifier = Modifier.fillMaxWidth().testTag("story_characters"),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = plot,
                            onValueChange = { viewModel.storyPlot.value = it },
                            label = { Text("ಕಥಾವಸ್ತು / Story Concept / Plot idea") },
                            modifier = Modifier.fillMaxWidth().height(100.dp).testTag("story_plot"),
                            maxLines = 4
                        )
                        // Genre selection
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("ಪ್ರಕಾರ / Genre:", fontSize = 14.sp)
                            listOf("Moral", "Adventure", "Fairy Tale", "Mystery").forEach { gen ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.clickable { viewModel.storyGenre.value = gen }
                                ) {
                                    RadioButton(
                                        selected = genre == gen,
                                        onClick = { viewModel.storyGenre.value = gen }
                                    )
                                    val textKn = when (gen) {
                                        "Moral" -> "ನೀತಿ"
                                        "Adventure" -> "ಸಾಹಸ"
                                        "Fairy Tale" -> "ಪರಿ"
                                        else -> "ರಹಸ್ಯ"
                                    }
                                    Text(textKn, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                    "Speech" -> {
                        val occasion by viewModel.speechOccasion.collectAsStateWithLifecycle()
                        val audience by viewModel.speechAudience.collectAsStateWithLifecycle()
                        val duration by viewModel.speechDuration.collectAsStateWithLifecycle()
                        val points by viewModel.speechPoints.collectAsStateWithLifecycle()

                        OutlinedTextField(
                            value = occasion,
                            onValueChange = { viewModel.speechOccasion.value = it },
                            label = { Text("ಸಂದರ್ಭ / Occasion (e.g. Kannada Rajyotsava)") },
                            modifier = Modifier.fillMaxWidth().testTag("speech_occasion"),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = points,
                            onValueChange = { viewModel.speechPoints.value = it },
                            label = { Text("ಭಾಷಣದ ಧೇಯಗಳು / Key Messages to mention") },
                            modifier = Modifier.fillMaxWidth().height(100.dp).testTag("speech_points"),
                            maxLines = 4
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Duration selection
                            Column(modifier = Modifier.weight(1f)) {
                                Text("ಸಮಯ / Duration", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(
                                        selected = duration == "2 Minutes",
                                        onClick = { viewModel.speechDuration.value = "2 Minutes" }
                                    )
                                    Text("2 Min", fontSize = 12.sp)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(
                                        selected = duration == "3 Minutes",
                                        onClick = { viewModel.speechDuration.value = "3 Minutes" }
                                    )
                                    Text("3 Min", fontSize = 12.sp)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(
                                        selected = duration == "5 Minutes",
                                        onClick = { viewModel.speechDuration.value = "5 Minutes" }
                                    )
                                    Text("5 Min", fontSize = 12.sp)
                                }
                            }
                            // Audience selection
                            Column(modifier = Modifier.weight(1f)) {
                                Text("ಶ್ರೋತೃಗಳು / Audience", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(
                                        selected = audience == "Students",
                                        onClick = { viewModel.speechAudience.value = "Students" }
                                    )
                                    Text("ವಿದ್ಯಾರ್ಥಿ", fontSize = 12.sp)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(
                                        selected = audience == "Teachers",
                                        onClick = { viewModel.speechAudience.value = "Teachers" }
                                    )
                                    Text("ಗುರುಗಳು", fontSize = 12.sp)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(
                                        selected = audience == "General",
                                        onClick = { viewModel.speechAudience.value = "General" }
                                    )
                                    Text("ಸಾರ್ವಜನಿಕ", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                    "Homework" -> {
                        val question by viewModel.homeworkQuestion.collectAsStateWithLifecycle()
                        val grade by viewModel.homeworkGrade.collectAsStateWithLifecycle()
                        val hwSubject by viewModel.homeworkSubject.collectAsStateWithLifecycle()

                        OutlinedTextField(
                            value = hwSubject,
                            onValueChange = { viewModel.homeworkSubject.value = it },
                            label = { Text("ವಿಷಯ / Subject (e.g. Science, Histoy)") },
                            modifier = Modifier.fillMaxWidth().testTag("homework_subject"),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = question,
                            onValueChange = { viewModel.homeworkQuestion.value = it },
                            label = { Text("ಪ್ರಶ್ನೆ ಅಥವಾ ಯೋಚನೆ / Home Work Question") },
                            modifier = Modifier.fillMaxWidth().height(100.dp).testTag("homework_question"),
                            maxLines = 4
                        )
                        // Grade/Class Selection
                        Text("ಕಲಿಕಾ ಹಂತ / School Grade:", fontSize = 14.sp)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf("Primary", "Middle School", "High", "College").forEach { gr ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (grade == gr) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { viewModel.homeworkGrade.value = gr }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val textKn = when (gr) {
                                        "Primary" -> "ಪ್ರಾಥಮಿಕ"
                                        "Middle School" -> "ಮಾಧ್ಯಮ"
                                        "High" -> "ಪ್ರೌಢ"
                                        else -> "ಕಾಲೇಜು"
                                    }
                                    Text(
                                        text = textKn,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (grade == gr) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    "Project" -> {
                        val title by viewModel.projectTitle.collectAsStateWithLifecycle()
                        val subject by viewModel.projectSubject.collectAsStateWithLifecycle()
                        val requirements by viewModel.projectRequirements.collectAsStateWithLifecycle()

                        OutlinedTextField(
                            value = title,
                            onValueChange = { viewModel.projectTitle.value = it },
                            label = { Text("ಪ್ರಾಜೆಕ್ಟ್‌ನ ಹೆಸರು / Project Title") },
                            modifier = Modifier.fillMaxWidth().testTag("project_title"),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = subject,
                            onValueChange = { viewModel.projectSubject.value = it },
                            label = { Text("ವಿಷಯ / Subject") },
                            modifier = Modifier.fillMaxWidth().testTag("project_subject"),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = requirements,
                            onValueChange = { viewModel.projectRequirements.value = it },
                            label = { Text("ಶಾಲಾ ಸೂಚನೆಗಳು / Guidelines or requirements") },
                            modifier = Modifier.fillMaxWidth().height(100.dp).testTag("project_requirements"),
                            maxLines = 4
                        )
                    }
                    "Notes" -> {
                        val topic by viewModel.notesTopic.collectAsStateWithLifecycle()
                        val style by viewModel.notesStyle.collectAsStateWithLifecycle()

                        OutlinedTextField(
                            value = topic,
                            onValueChange = { viewModel.notesTopic.value = it },
                            label = { Text("ಅಭ್ಯಾಸದ ವಿಷಯ / Topic of Study Note") },
                            modifier = Modifier.fillMaxWidth().testTag("notes_topic"),
                            singleLine = true
                        )
                        // Style layout selection
                        Text("ನೋಟುಗಳ ಶೈಲಿ / Notes Format:", fontSize = 14.sp)
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf("Bullet Points", "Detailed Summary", "Question-Answer").forEach { st ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewModel.notesStyle.value = st }
                                        .padding(vertical = 4.dp)
                                ) {
                                    RadioButton(
                                        selected = style == st,
                                        onClick = { viewModel.notesStyle.value = st }
                                    )
                                    val textKn = when (st) {
                                        "Bullet Points" -> "ಮುಖ್ಯಾಂಶಗಳು (Bullet Points)"
                                        "Detailed Summary" -> "ವಿವರವಾದ ಸಾರಾಂಶ (Detailed Summary)"
                                        else -> "ಪ್ರಶ್ನೋತ್ತರ ರೂಪ (Question-Answer)"
                                    }
                                    Text(textKn, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.resetForm() },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("reset_button")
                    ) {
                        Text("ಮರುಹೊಂದಿಸಿ / Reset")
                    }

                    Button(
                        onClick = { viewModel.generateContent() },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("generate_button"),
                        enabled = uiState !is UiState.Loading
                    ) {
                        if (uiState is UiState.Loading) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier
                                    .size(16.dp)
                                    .padding(end = 4.dp),
                                strokeWidth = 2.dp
                            )
                            Text("ರಚಿಸಲಾಗುತ್ತಿದೆ...")
                        } else {
                            Text("ಬರಹ ರಚಿಸಿ / Generate")
                        }
                    }
                }
            }
        }

        // Custom inspirational motto card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "\"ಚಿಂತಿಸಿ, ಬರೆಯಿರಿ, ಯಶಸ್ವಿಯಾಗಿರಿ!\"",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )
                Text(
                    text = "\"Think, Write, Succeed!\"",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
            }
        }

        // Dialog for Loading or Result Display
        if (showResultDialog) {
            AlertDialog(
                onDismissRequest = { showResultDialog = false },
                title = {
                    Text(
                        text = if (uiState is UiState.Success) "ಬರಹ ಯಶಸ್ವಿಯಾಗಿದೆ! / Generation Successful" else "ದೋಷ / Error",
                        fontWeight = FontWeight.Bold,
                        color = if (uiState is UiState.Success) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                        fontSize = 18.sp
                    )
                },
                text = {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 400.dp)
                    ) {
                        when (uiState) {
                            is UiState.Success -> {
                                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                    Text(
                                        text = uiState.response,
                                        fontSize = 14.sp,
                                        lineHeight = 20.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            is UiState.Error -> {
                                Text(
                                    text = uiState.message,
                                    color = MaterialTheme.colorScheme.error,
                                    fontSize = 14.sp
                                )
                            }
                            else -> {}
                        }
                    }
                },
                confirmButton = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (uiState is UiState.Success) {
                            IconButton(
                                onClick = {
                                    val clipboardManager = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                    val clip = android.content.ClipData.newPlainText("Writing AI Generated", uiState.response)
                                    clipboardManager.setPrimaryClip(clip)
                                    Toast.makeText(context, "ಕ್ಲಿಪ್‌ಬೋರ್ಡ್‌ಗೆ ನಕಲಿಸಲಾಗಿದೆ! (Copied!)", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.testTag("dialog_copy_btn")
                            ) {
                                Icon(Icons.Default.Share, contentDescription = "Copy text")
                                // wait, should be copy icon but standard is Share or let's create custom vector or just use Icons.Default.Share
                            }

                            Button(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("dialog_view_history_btn"),
                                onClick = {
                                    showResultDialog = false
                                    viewModel.selectDocument(viewModel.allDocuments.value.firstOrNull())
                                }
                            ) {
                                Text("ಪೂರ್ತಿ ವೀಕ್ಷಿಸಿ / View & Share")
                            }
                        } else {
                            Button(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("dialog_dismiss_btn"),
                                onClick = { showResultDialog = false }
                            ) {
                                Text("ಸರಿ / OK")
                            }
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun HistoryScreen(viewModel: WritingViewModel) {
    val searchQueries by viewModel.searchQuery.collectAsStateWithLifecycle()
    val documents by viewModel.searchedDocuments.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "ನಿಮ್ಮ ಬರಹಗಳ ಇತಿಹಾಸ / Your Saved Writings",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        OutlinedTextField(
            value = searchQueries,
            onValueChange = { viewModel.updateSearchQuery(it) },
            label = { Text("ಹುಡುಕಿ / Search title, content...") },
            modifier = Modifier.fillMaxWidth().testTag("search_history_input"),
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            trailingIcon = {
                if (searchQueries.isNotEmpty()) {
                    IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true
        )

        if (documents.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "No essays",
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    )
                    Text(
                        text = if (searchQueries.isEmpty()) "ಯಾವುದೇ ಬರಹ ಕಂಡುಬಂದಿಲ್ಲ. ಪ್ರತ್ಯೇಕ ಬರೆಯುವಿಕೆ ಆರಂಭಿಸಿ!" else "ಯಾವುದೇ ಫಲಿತಾಂಶಗಳಿಲ್ಲ.",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("history_list"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(documents, key = { it.id }) { doc ->
                    DocumentCard(
                        document = doc,
                        onClick = { viewModel.selectDocument(doc) },
                        onToggleFavorite = { viewModel.toggleFavorite(doc) },
                        onDelete = { viewModel.deleteDocument(doc.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun DocumentCard(
    document: SavedDocument,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }
    val formattedDate = remember(document.timestamp) { dateFormat.format(Date(document.timestamp)) }

    val categoryColor = when (document.category) {
        "Letter" -> MaterialTheme.colorScheme.primaryContainer
        "Essay" -> MaterialTheme.colorScheme.secondaryContainer
        "Story" -> MaterialTheme.colorScheme.tertiaryContainer
        "Speech" -> Color(0xFFFDE7E7) // Custom beautiful tone
        "Homework" -> Color(0xFFE2F0D9)
        "Project" -> Color(0xFFFFF2CC)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("doc_card_${document.id}"),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Category Tag
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(categoryColor)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    val catKn = when (document.category) {
                        "Letter" -> "ಪತ್ರ"
                        "Essay" -> "ಪ್ರಬಂಧ"
                        "Story" -> "ಕಥೆ"
                        "Speech" -> "ಭಾಷಣ"
                        "Homework" -> "ಕೋಣೆಯ ಕೆಲಸ"
                        "Project" -> "ಪ್ರಾಜೆಕ್ಟ್"
                        else -> "ಟಿಪ್ಪಣಿ"
                    }
                    Text(
                        text = "$catKn (${document.language})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }

                Row {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("doc_fav_${document.id}")
                    ) {
                        Icon(
                            imageVector = if (document.isFavorite) Icons.Default.Star else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (document.isFavorite) Color(0xFFFFB300) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("doc_del_${document.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = document.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = document.prompt,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Text preview
            Text(
                text = document.content,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = formattedDate,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}

@Composable
fun DocumentDetailScreen(
    document: SavedDocument,
    onBack: () -> Unit,
    onToggleFavorite: (SavedDocument) -> Unit,
    onDelete: (SavedDocument) -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scrollState = rememberScrollState()

    val dateFormat = remember { SimpleDateFormat("dd MMMM yyyy, hh:mm a", Locale.getDefault()) }
    val formattedDate = remember(document.timestamp) { dateFormat.format(Date(document.timestamp)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Back toolbar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("detail_back_btn")
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }

            Text(
                text = "ಬರಹ ಸ್ವೀಕಾರ / Document",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Row {
                IconButton(
                    onClick = { onToggleFavorite(document) },
                    modifier = Modifier.testTag("detail_fav_btn")
                ) {
                    Icon(
                        imageVector = if (document.isFavorite) Icons.Default.Star else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (document.isFavorite) Color(0xFFFFB300) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = { onDelete(document) },
                    modifier = Modifier.testTag("detail_delete_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Document Details Area
        Column(
            modifier = Modifier
                .weight(1.0f)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = document.title,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AssistChip(
                    onClick = {},
                    label = { Text("Category: ${document.category}") }
                )
                AssistChip(
                    onClick = {},
                    label = { Text("Language: ${document.language}") }
                )
            }

            Text(
                text = "Prompt: ${document.prompt}",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary
            )

            HorizontalDivider()

            SelectionContainer {
                Text(
                    text = document.content,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp)
                        .testTag("detail_content_text")
                )
            }
        }

        HorizontalDivider()

        Spacer(modifier = Modifier.height(12.dp))

        // Share actions dock
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = {
                    clipboardManager.setText(AnnotatedString(document.content))
                    Toast.makeText(context, "ಕ್ಲಿಪ್‌ಬೋರ್ಡ್‌ಗೆ ನಕಲಿಸಲಾಗಿದೆ! (Copied!)", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("copy_text_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
            ) {
                Icon(Icons.Default.Share, contentDescription = "Copy") // Let's keep icon representing action
                Spacer(modifier = Modifier.width(8.dp))
                Text("ನಕಲಿಸಿ / Copy Text")
            }

            Button(
                onClick = {
                    val sendIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, "${document.title}\n\n${document.content}\n\nGenerated by Writing AI App")
                        type = "text/plain"
                    }
                    val shareIntent = Intent.createChooser(sendIntent, "Share Writing")
                    context.startActivity(shareIntent)
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("share_text_btn")
            ) {
                Icon(Icons.Default.Share, contentDescription = "Share")
                Spacer(modifier = Modifier.width(8.dp))
                Text("ಹಂಚಿಕೊಳ್ಳಿ / Share")
            }
        }
    }
}

// Helper to make selected text copyable
@Composable
fun SelectionContainer(content: @Composable () -> Unit) {
    androidx.compose.foundation.text.selection.SelectionContainer {
        content()
    }
}

@Composable
fun AboutScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Edit,
            contentDescription = "Writing AI Logo",
            modifier = Modifier.size(96.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "Writing AI (ಬರಹ ಸಹಾಯಕಿ)",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "ಆವೃತ್ತಿ / Version 1.0.0",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "ಉದ್ದೇಶ / Mission Statement:",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "ಕನ್ನಡ ಬರಹ ಕೌಶಲ್ಯಗಳನ್ನು ಹೆಚ್ಕಿಸಲು, ವಿದ್ಯಾರ್ಥಿಗಳು ಮತ್ತು ಶಿಕ್ಷಕರಿಗೆ ಸುಲಭವಾಗಿ ಮತ್ತು ವೇಗವಾಗಿ ಶೈಕ್ಷಣಿಕ ಬರಹಗಳನ್ನು ಸೃಜಿಸಲು ಇದು ಸಹಾಯ ಮಾಡುತ್ತದೆ.\n\n" +
                            "This application helps students and teachers instantly create Letters, Essays, Stories, Speeches, Projects, and study Notes in Kannada, English, and Hindi using cutting-edge AI.",
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "ಪ್ರಮುಖ ವೈಶಿಷ್ಟ್ಯಗಳು / Highlights:",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                val features = listOf(
                    "ಪತ್ರ ಬರಹ ಸೃಜಕ (Letter Writer)",
                    "ವಿವರವಾದ ಪ್ರಬಂಧಗಳು (Accurate Essays)",
                    "ನೀತಿ ಹಾಗೂ ಮನರಂಜನಾ ಕಥೆಗಳು (Creative Stories)",
                    "ಮನಮುಟ್ಟುವ ಭಾಷಣಗಳು (Inspiring Speeches)",
                    "ಮನೆಗೆಲಸ ಹಾಗೂ ಪ್ರಾಜೆಕ್ಟ್ ಸಹಾಯಕ (Homework & Project Aid)",
                    "ಕಲಿಕಾ ನೋಟ್ಸ್ ನಿರ್ಮಾಪಕ (Study Revision Notes)",
                    "ಕನ್ನಡ, ಹಿಂದಿ ಮತ್ತು ಇಂಗ್ಲಿಷ್ ಭಾಷಾ ಬೆಂಬಲ (Three Language Support)"
                )

                features.forEach { feat ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "check",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = feat,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1.0f))

        Text(
            text = "Motto: Think, Write, Succeed!\nಚಿಂತಿಸಿ, ಬರೆಯಿರಿ, ಯಶಸ್ವಿಯಾಗಿರಿ!",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 12.dp)
        )
    }
}

private object ControlFlowService {
    const val DEFAULT_PROGRESS_BAR_SIZE = 40
}
