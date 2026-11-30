package com.example.vrgtest.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.vrgtest.NewsApplication
import com.example.vrgtest.data.models.CategoryType
import com.example.vrgtest.data.models.NewsItem
import com.example.vrgtest.data.repositories.NewsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface NewsFeedStatus {
    object Loading : NewsFeedStatus
    object Success : NewsFeedStatus
    data class Error(val message: String? = null) : NewsFeedStatus
}

data class NewsUiState(
    val feedStatus: NewsFeedStatus = NewsFeedStatus.Loading,
    val newsList: List<NewsItem> = emptyList(),
    val totalNews: Int = 0,
    val selectedNewsItem: NewsItem? = null,
    val searchQuery: String = "",
    val selectedCategory: CategoryType = CategoryType.General
)

class NewsViewModel(private val newsRepository: NewsRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(NewsUiState())
    val uiState: StateFlow<NewsUiState> = _uiState.asStateFlow()

    init {
        getNews()
    }

    fun getNews() {
        viewModelScope.launch {
            _uiState.update { it.copy(feedStatus = NewsFeedStatus.Loading) }
            try {
                val result = newsRepository.getNews()
                _uiState.update {
                    it.copy(
                        feedStatus = NewsFeedStatus.Success,
                        newsList = result.articles,
                        totalNews = result.totalResults
                    )
                }
            } catch (e: IOException) {
                _uiState.update { it.copy(feedStatus = NewsFeedStatus.Error("Network error")) }
            } catch (e: HttpException) {
                _uiState.update { it.copy(feedStatus = NewsFeedStatus.Error("Server error")) }
            }
        }
    }

    fun getNewsByCategory(){
        viewModelScope.launch {
            _uiState.update { it.copy(feedStatus = NewsFeedStatus.Loading) }
            try {
                val result = newsRepository.getNewsByCategory(_uiState.value.selectedCategory)
                _uiState.update {
                    it.copy(
                        feedStatus = NewsFeedStatus.Success,
                        newsList = result.articles,
                        totalNews = result.totalResults
                    )
                }
            } catch (e: IOException) {
                _uiState.update { it.copy(feedStatus = NewsFeedStatus.Error("Network error")) }
            } catch (e: HttpException) {
                _uiState.update { it.copy(feedStatus = NewsFeedStatus.Error("Server error")) }
            }
        }
    }

    fun searchNews() {
        val query = _uiState.value.searchQuery
        if (query.isNotBlank()) {
            viewModelScope.launch {
                _uiState.update { it.copy(feedStatus = NewsFeedStatus.Loading) }
                try {
                    val result = newsRepository.searchNews(query)
                    _uiState.update {
                        it.copy(
                            feedStatus = NewsFeedStatus.Success,
                            newsList = result.articles,
                            totalNews = result.totalResults
                        )
                    }
                } catch (e: IOException) {
                    _uiState.update { it.copy(feedStatus = NewsFeedStatus.Error("Network error")) }
                } catch (e: HttpException) {
                    _uiState.update { it.copy(feedStatus = NewsFeedStatus.Error("Server error")) }
                }
            }
        }
    }

    fun selectNewsItem(newsItem: NewsItem) {
        _uiState.update { currentState ->
            currentState.copy(selectedNewsItem = newsItem)
        }
    }

    fun selectCategory(category: CategoryType){
        _uiState.update { currentState ->
            currentState.copy(selectedCategory = category)
        }
    }

    fun updateQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun resetQuery() {
        _uiState.update { it.copy(searchQuery = "") }
        getNews()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as NewsApplication)
                val newsRepository = application.container.newsRepository
                NewsViewModel(newsRepository = newsRepository)
            }
        }
    }
}