package com.qnetexam.qnetexan.ui.mocktest

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.qnetexam.qnetexan.data.model.Question
import com.qnetexam.qnetexan.data.repository.QuestionRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MockTestViewModel(
    private val repository: QuestionRepository,
    private val subject: String
) : ViewModel() {

    private val _showAdEvent = MutableSharedFlow<Unit>()
    val showAdEvent: SharedFlow<Unit> = _showAdEvent.asSharedFlow()

    private val _questions = MutableStateFlow<List<Question>>(emptyList())
    val questions: StateFlow<List<Question>> = _questions.asStateFlow()

    private val _currentIndex = MutableStateFlow(0)
    val currentIndex: StateFlow<Int> = _currentIndex.asStateFlow()

    private val _score = MutableStateFlow(0)
    val score: StateFlow<Int> = _score.asStateFlow()

    private val _timeLeft = MutableStateFlow(1800L) // 30 minutes in seconds
    val timeLeft: StateFlow<Long> = _timeLeft.asStateFlow()

    private val _isFinished = MutableStateFlow(false)
    val isFinished: StateFlow<Boolean> = _isFinished.asStateFlow()

    private val _userAnswers = MutableStateFlow<Map<Int, Boolean>>(emptyMap()) // index to isCorrect
    val userAnswers: StateFlow<Map<Int, Boolean>> = _userAnswers.asStateFlow()

    private var timerJob: Job? = null

    init {
        loadQuestions()
        startTimer()
    }

    private fun loadQuestions() {
        viewModelScope.launch {
            _questions.value = repository.getRandomQuestions(subject, 20)
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_timeLeft.value > 0 && !_isFinished.value) {
                delay(1000)
                _timeLeft.value -= 1
            }
            if (_timeLeft.value <= 0) {
                finishTest()
            }
        }
    }

    fun answerQuestion(isCorrect: Boolean) {
        val currentMap = _userAnswers.value.toMutableMap()
        currentMap[_currentIndex.value] = isCorrect
        _userAnswers.value = currentMap

        if (isCorrect) {
            _score.value += 1
        }

        if (_currentIndex.value < _questions.value.size - 1) {
            _currentIndex.value += 1
        } else {
            finishTest()
        }
    }

    fun previousQuestion() {
        if (_currentIndex.value > 0) {
            _currentIndex.value -= 1
        }
    }

    private fun finishTest() {
        _isFinished.value = true
        timerJob?.cancel()
        viewModelScope.launch {
            _showAdEvent.emit(Unit)
        }
    }

    fun formatTime(seconds: Long): String {
        val minutes = seconds / 60
        val remainingSeconds = seconds % 60
        return "%02d:%02d".format(minutes, remainingSeconds)
    }
}

class MockTestViewModelFactory(
    private val repository: QuestionRepository,
    private val subject: String
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MockTestViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MockTestViewModel(repository, subject) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
