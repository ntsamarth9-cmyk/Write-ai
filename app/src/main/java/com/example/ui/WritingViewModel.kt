package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.DocumentRepository
import com.example.data.SavedDocument
import com.example.network.GeminiApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface UiState {
    object Idle : UiState
    object Loading : UiState
    data class Success(val response: String) : UiState
    data class Error(val message: String) : UiState
}

class WritingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: DocumentRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = DocumentRepository(database.savedDocumentDao())
    }

    // UI state flows
    val allDocuments: StateFlow<List<SavedDocument>> = repository.allDocuments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteDocuments: StateFlow<List<SavedDocument>> = repository.favoriteDocuments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    // Search
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val searchedDocuments: StateFlow<List<SavedDocument>> = _searchQuery
        .debounce(300)
        .flatMapLatest { query ->
            if (query.isBlank()) {
                repository.allDocuments
            } else {
                repository.searchDocuments(query)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Currently viewed saved document
    private val _selectedDocument = MutableStateFlow<SavedDocument?>(null)
    val selectedDocument: StateFlow<SavedDocument?> = _selectedDocument.asStateFlow()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectDocument(document: SavedDocument?) {
        _selectedDocument.value = document
    }

    // Input States
    var currentLanguage = MutableStateFlow("Kannada")
    var currentCategory = MutableStateFlow("Letter")

    // Form inputs
    // Letter
    val letterSender = MutableStateFlow("")
    val letterRecipient = MutableStateFlow("")
    val letterSubject = MutableStateFlow("")
    val letterPoints = MutableStateFlow("")
    val letterTone = MutableStateFlow("Formal") // Formal, Personal

    // Essay
    val essayTopic = MutableStateFlow("")
    val essayPoints = MutableStateFlow("")
    val essayLength = MutableStateFlow("Medium") // Short, Medium, Long

    // Story
    val storyGenre = MutableStateFlow("Moral") // Moral, Adventure, Fairy Tale, Mystery
    val storyCharacters = MutableStateFlow("")
    val storyPlot = MutableStateFlow("")

    // Speech
    val speechOccasion = MutableStateFlow("")
    val speechAudience = MutableStateFlow("Students") // Students, Teachers, General
    val speechDuration = MutableStateFlow("3 Minutes") // 2 Minutes, 3 Minutes, 5 Minutes
    val speechPoints = MutableStateFlow("")

    // Homework
    val homeworkQuestion = MutableStateFlow("")
    val homeworkGrade = MutableStateFlow("Middle School") // Primary, Middle, High, College
    val homeworkSubject = MutableStateFlow("General")

    // Project
    val projectTitle = MutableStateFlow("")
    val projectSubject = MutableStateFlow("")
    val projectRequirements = MutableStateFlow("")

    // Notes
    val notesTopic = MutableStateFlow("")
    val notesStyle = MutableStateFlow("Bullet Points") // Bullet Points, Detailed Summary, Question-Answer

    // Reset Form Fields
    fun resetForm() {
        letterSender.value = ""
        letterRecipient.value = ""
        letterSubject.value = ""
        letterPoints.value = ""
        letterTone.value = "Formal"

        essayTopic.value = ""
        essayPoints.value = ""
        essayLength.value = "Medium"

        storyGenre.value = "Moral"
        storyCharacters.value = ""
        storyPlot.value = ""

        speechOccasion.value = ""
        speechAudience.value = "Students"
        speechDuration.value = "3 Minutes"
        speechPoints.value = ""

        homeworkQuestion.value = ""
        homeworkGrade.value = "Middle School"
        homeworkSubject.value = "General"

        projectTitle.value = ""
        projectSubject.value = ""
        projectRequirements.value = ""

        notesTopic.value = ""
        notesStyle.value = "Bullet Points"

        _uiState.value = UiState.Idle
    }

    // Construct the prompt and generate content using Gemini
    fun generateContent() {
        val category = currentCategory.value
        val lang = currentLanguage.value

        val prompt = when (category) {
            "Letter" -> {
                val sender = letterSender.value.ifBlank { "A Writer" }
                val recipient = letterRecipient.value.ifBlank { "The Recipient" }
                val subject = letterSubject.value.ifBlank { "General Request" }
                val points = letterPoints.value.ifBlank { "None specified" }
                val tone = letterTone.value

                "Write a $tone letter in $lang language from '$sender' to '$recipient' on the subject of '$subject'.\n" +
                "Ensure to cover the following points: $points.\n" +
                "Please format it beautifully as a standard letter structure with proper headings, date placeholder, greetings, body paragraphs, and concluding signature block."
            }
            "Essay" -> {
                val topic = essayTopic.value.ifBlank { "Importance of Education" }
                val points = essayPoints.value.ifBlank { "None specified" }
                val length = essayLength.value

                "Write an impressive essay in $lang language on the topic: '$topic'.\n" +
                "Length: $length.\n" +
                "Structure it with:\n" +
                "1. A beautiful, catchy Title.\n" +
                "2. An engaging Introduction.\n" +
                "3. Body paragraphs with relevant, clean subtitles highlighting: $points.\n" +
                "4. A clear, impactful Conclusion.\n" +
                "Keep the language elegant, grammar-correct, and academically sound."
            }
            "Story" -> {
                val genre = storyGenre.value
                val characters = storyCharacters.value.ifBlank { "Main hero" }
                val plot = storyPlot.value.ifBlank { "A helpful journey" }

                "Create an imaginative $genre story in $lang language.\n" +
                "Characters: $characters.\n" +
                "Plot outline: $plot.\n" +
                "The story must be well-paced, engaging, and suitable for students or educational storytelling. End the story with a clear, beautiful moral lessons block."
            }
            "Speech" -> {
                val occasion = speechOccasion.value.ifBlank { "Independence Day / School Day" }
                val audience = speechAudience.value
                val duration = speechDuration.value
                val points = speechPoints.value.ifBlank { "Important value points" }

                "Prepare an inspiring speech in $lang language for the occasion/event: '$occasion'.\n" +
                "Audience: $audience.\n" +
                "Expected Duration: $duration.\n" +
                "Key points: $points.\n" +
                "Start with polite, motivating salutations for teachers, guests, and friends. Frame the body of the speech with relatable stories, historical facts, or quotes. Conclude elegantly with a motivational thank you message."
            }
            "Homework" -> {
                val question = homeworkQuestion.value.ifBlank { "Explain photosynthesis." }
                val grade = homeworkGrade.value
                val subject = homeworkSubject.value

                "Provide a clear, accurate, and educational homework answer in $lang language.\n" +
                "Subject: $subject.\n" +
                "Grade Level: $grade.\n" +
                "Question: '$question'.\n" +
                "Give a simple definition, detailed key points, a practical step-by-step explanation, and a relatable analogy/example to help the student learn effectively."
            }
            "Project" -> {
                val title = projectTitle.value.ifBlank { "Save Water Campaign" }
                val subject = projectSubject.value.ifBlank { "Science" }
                val req = projectRequirements.value.ifBlank { "General school model project guidelines." }

                "Generate complete school project outlines, references, and content guidance in $lang language for a project titled: '$title'.\n" +
                "Subject Area: $subject.\n" +
                "Special Requirements: $req.\n" +
                "Format this into a direct template with Sections:\n" +
                "1. Title Page and Project Objectives.\n" +
                "2. Introduction & Background information.\n" +
                "3. Main project points and core theories.\n" +
                "4. Easy experiments/activities that students can demonstrate.\n" +
                "5. Final report conclusions and list of reference links / book suggestions."
            }
            "Notes" -> {
                val topic = notesTopic.value.ifBlank { "Newton's Laws of Motion" }
                val style = notesStyle.value

                "Create beautiful, precise, and easily readable study notes on the topic: '$topic' in $lang language.\n" +
                "Format: $style.\n" +
                "Break down the concept into structured headers, clear bullet points, critical formulas/definitions to remember, and quick QA summary blocks for easy exam revision."
            }
            else -> "Write a helpful text in $lang language about the theme: $category"
        }

        val systemPrompt = "You are 'Writing AI' (ಬರಹ ಸಹಾಯಕ) - an expert, friendly AI assistant designed specifically for students and teachers " +
                "to easily compose high-quality educational content in Kannada (ಕನ್ನಡ), English, and Hindi (हिंदी).\n" +
                "Your responses should be culturally respectful, correct in grammar, formatted beautifully with headers, bullet points, and paragraphs " +
                "so that they can be easily read, studied, or copied immediately.\n" +
                "If the chosen language is Kannada, use correct, classical yet modern Kannada vocabulary, clear spellings, " +
                "and maintain a beautiful scholarly structure. Motto: 'Think, Write, Succeed!'"

        _uiState.value = UiState.Loading

        viewModelScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    GeminiApiClient.generateWriting(prompt, systemPrompt)
                }

                if (response == "API_KEY_ERROR") {
                    _uiState.value = UiState.Error(
                        "API Key missing or invalid. Please configure your GEMINI_API_KEY in the Secrets panel."
                    )
                } else if (response.startsWith("Error:")) {
                    _uiState.value = UiState.Error(response)
                } else {
                    _uiState.value = UiState.Success(response)
                    
                    // Automatically save to local history in background!
                    val documentTitle = getDocumentTitleForCategory(category)
                    val document = SavedDocument(
                        title = documentTitle,
                        category = category,
                        language = lang,
                        prompt = getCurrentPromptSummary(category),
                        content = response,
                        timestamp = System.currentTimeMillis()
                    )
                    withContext(Dispatchers.IO) {
                        repository.insertDocument(document)
                    }
                }
            } catch (e: Exception) {
                _uiState.value = UiState.Error("An unexpected error occurred: ${e.localizedMessage}")
            }
        }
    }

    private fun getDocumentTitleForCategory(category: String): String {
        return when (category) {
            "Letter" -> if (letterSubject.value.isNotBlank()) "Letter: ${letterSubject.value}" else "Letter Application"
            "Essay" -> if (essayTopic.value.isNotBlank()) "Essay: ${essayTopic.value}" else "Educational Essay"
            "Story" -> if (storyCharacters.value.isNotBlank()) "Story: ${storyCharacters.value}" else "Creative Story"
            "Speech" -> if (speechOccasion.value.isNotBlank()) "Speech: ${speechOccasion.value}" else "Speech Draft"
            "Homework" -> if (homeworkQuestion.value.isNotBlank()) "Homework: ${homeworkQuestion.value}" else "Homework Answer"
            "Project" -> if (projectTitle.value.isNotBlank()) "Project: ${projectTitle.value}" else "Project Outline"
            "Notes" -> if (notesTopic.value.isNotBlank()) "Notes: ${notesTopic.value}" else "Study Notes"
            else -> "$category Draft"
        }
    }

    private fun getCurrentPromptSummary(category: String): String {
        return when (category) {
            "Letter" -> "Letter from ${letterSender.value} to ${letterRecipient.value} about ${letterSubject.value}"
            "Essay" -> "Essay on ${essayTopic.value} (${essayLength.value})"
            "Story" -> "$storyGenre story about ${storyCharacters.value}"
            "Speech" -> "${speechDuration.value} speech/presentation for ${speechOccasion.value}"
            "Homework" -> "Grade ${homeworkGrade.value} ${homeworkSubject.value} QA: ${homeworkQuestion.value}"
            "Project" -> "${projectSubject.value} project: ${projectTitle.value}"
            "Notes" -> "Core study notes on ${notesTopic.value}"
            else -> "AI Draft"
        }
    }

    // Database Actions
    fun insertManualDocument(document: SavedDocument) {
        viewModelScope.launch {
            repository.insertDocument(document)
        }
    }

    fun toggleFavorite(document: SavedDocument) {
        viewModelScope.launch {
            val updated = document.copy(isFavorite = !document.isFavorite)
            repository.updateDocument(updated)
            // If the currently viewed document is this one, update the selection too
            if (_selectedDocument.value?.id == document.id) {
                _selectedDocument.value = updated
            }
        }
    }

    fun deleteDocument(id: Int) {
        viewModelScope.launch {
            repository.deleteDocumentById(id)
            if (_selectedDocument.value?.id == id) {
                _selectedDocument.value = null
            }
        }
    }
}
