package com.qnetexam.qnetexan.ui.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.qnetexam.qnetexan.data.model.Question
import com.qnetexam.qnetexan.data.repository.QuestionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(repository: QuestionRepository, subject: String) : ViewModel() {

    val categories: StateFlow<List<String>> = repository.getCategoriesBySubject(subject)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val questions: StateFlow<List<Question>> = _selectedCategory.flatMapLatest { category ->
        if (category == null) {
            repository.getAllQuestionsBySubject(subject)
        } else {
            repository.getQuestionsByCategoryAndSubject(subject, category)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun selectCategory(category: String?) {
        _selectedCategory.value = category
    }
}

@Suppress("UNCHECKED_CAST")
class HomeViewModelFactory(
    private val repository: QuestionRepository,
    private val subject: String
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            return HomeViewModel(repository, subject) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
