package com.qnetexam.qnetexan.ui.flashcard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.qnetexam.qnetexan.data.model.Question
import com.qnetexam.qnetexan.data.repository.QuestionRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val AD_CLICK_THRESHOLD = 7

class FlashcardViewModel(
    private val repository: QuestionRepository,
    private val subject: String,
    private val category: String?,
    private val showOnlyFavorites: Boolean,
    private val randomOrder: Boolean
) : ViewModel() {

    private val _allQuestions = MutableStateFlow<List<Question>>(emptyList())
    val allQuestions: StateFlow<List<Question>> = _allQuestions.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)

    private var adClickCounter = 0
    private val _showAdEvent = MutableSharedFlow<Unit>()
    val showAdEvent = _showAdEvent.asSharedFlow()

    val currentQuestion: StateFlow<Question?> = combine(
        _allQuestions,
        _currentQuestionIndex
    ) { questions, index ->
        questions.getOrNull(index)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = null
    )

    val totalQuestions: StateFlow<Int> = _allQuestions.map { it.size }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = 0
        )
    val currentQuestionNumber: StateFlow<Int> = _currentQuestionIndex.map { if (_allQuestions.value.isNotEmpty()) it + 1 else 0 }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = 0
        )


    init {
        loadQuestions()
    }

    private fun loadQuestions() {
        viewModelScope.launch {
            val questionsFlow = when {
                showOnlyFavorites -> repository.getFavoritedQuestionsBySubject(subject)
                category != null -> repository.getQuestionsByCategoryAndSubject(subject, category)
                else -> repository.getAllQuestionsBySubject(subject)
            }
            
            var questions = questionsFlow.first()
            if (randomOrder) {
                questions = questions.shuffled()
            }
            _allQuestions.value = questions
            _currentQuestionIndex.value = 0
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            currentQuestion.value?.let { question ->
                val newFavStatus = !question.isFavorite
                repository.updateFavoriteStatus(question.id, newFavStatus)
                
                if (showOnlyFavorites && !newFavStatus) {
                    val newList = _allQuestions.value.filter { it.id != question.id }
                    val oldIndex = _currentQuestionIndex.value
                    _allQuestions.value = newList
                    if (oldIndex >= newList.size && newList.isNotEmpty()) {
                        _currentQuestionIndex.value = newList.size - 1
                    }
                } else {
                    val newList = _allQuestions.value.map {
                        if (it.id == question.id) it.copy(isFavorite = newFavStatus) else it
                    }
                    _allQuestions.value = newList
                }
            }
        }
    }

    private fun onNavigate() {
        adClickCounter++
        if (adClickCounter >= AD_CLICK_THRESHOLD) {
            adClickCounter = 0
            _showAdEvent.tryEmit(Unit)
        }
    }

    fun nextQuestion() {
        if (_allQuestions.value.isEmpty()) return
        if (_currentQuestionIndex.value < _allQuestions.value.size - 1) {
            _currentQuestionIndex.value++
        } else {
            _currentQuestionIndex.value = 0 // Loop back to the beginning
        }
        onNavigate()
    }

    fun previousQuestion() {
        if (_allQuestions.value.isEmpty()) return
        if (_currentQuestionIndex.value > 0) {
            _currentQuestionIndex.value--
        } else {
            _currentQuestionIndex.value = _allQuestions.value.size - 1 // Loop to the end
        }
        onNavigate()
    }
}

@Suppress("UNCHECKED_CAST")
class FlashcardViewModelFactory(
    private val repository: QuestionRepository,
    private val subject: String,
    private val category: String?,
    private val showOnlyFavorites: Boolean,
    private val randomOrder: Boolean
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FlashcardViewModel::class.java)) {
            return FlashcardViewModel(repository, subject, category, showOnlyFavorites, randomOrder) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
