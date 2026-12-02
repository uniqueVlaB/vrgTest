package com.example.vrgtest.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.vrgtest.NewsApplication
import com.example.vrgtest.data.db.PaginationValuesRepository
import com.example.vrgtest.data.models.NewsItem
import com.example.vrgtest.data.models.PaginationValues
import com.example.vrgtest.data.repositories.NewsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface NewsFeedStatus {
    object Loading : NewsFeedStatus
    object Success : NewsFeedStatus
    data class Error(val message: String? = null) : NewsFeedStatus
}

data class MainUiState(
    val feedStatus: NewsFeedStatus = NewsFeedStatus.Loading,
    val newsList: List<NewsItem> = emptyList(),
    val selectedNewsItem: NewsItem? = null,
    val searchQuery: String = ""
)

class MainScreenViewModel(
    private val newsRepository: NewsRepository,
    private val paginationValuesRepository: PaginationValuesRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())

    val paginationValuesState: StateFlow<PaginationValues> =
        paginationValuesRepository.getByIdStream(HomeDestination.route)
            .map { it ?: PaginationValues(screenId = HomeDestination.route) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = PaginationValues(screenId = HomeDestination.route)
            )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var _lastCalledRequest: (resetPage: Boolean) -> Unit = ::getNews

    init {
        getNews()
    }

    private suspend fun getOrCreatePaginationValues(): PaginationValues {
        val existing = paginationValuesRepository.getById(HomeDestination.route)
        if (existing != null) {
            return existing
        }
        val defaultValues = PaginationValues(
            screenId = HomeDestination.route
        )
        paginationValuesRepository.insert(defaultValues)
        return defaultValues
    }

    private suspend fun resetPage(): PaginationValues {
        val existing = getOrCreatePaginationValues()
        val resetValues = existing.copy(currentPage = 1, totalItems = 0)
        paginationValuesRepository.update(resetValues)
        return resetValues
    }

    fun getNews(resetPage: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(feedStatus = NewsFeedStatus.Loading) }
            try {
                val paginationValues = if (resetPage) {
                    resetPage()
                } else {
                    getOrCreatePaginationValues()
                }

                val result = newsRepository.getNews(
                    page = paginationValues.currentPage,
                    pageSize = paginationValues.itemsPerPage
                )

                _uiState.update { currentState ->
                    currentState.copy(
                        feedStatus = NewsFeedStatus.Success,
                        newsList = result.articles
                    )
                }

                paginationValuesRepository.update(
                    paginationValues.copy(
                        totalItems = result.totalResults
                    )
                )
                _lastCalledRequest = ::getNews
            } catch (e: IOException) {
                _uiState.update { it.copy(feedStatus = NewsFeedStatus.Error("Network error")) }
            } catch (e: HttpException) {
                _uiState.update { it.copy(feedStatus = NewsFeedStatus.Error("Server error")) }
            }
        }
    }

    fun searchNews(resetPage: Boolean = false) {
        val query = _uiState.value.searchQuery
        if (query.isNotBlank()) {
            viewModelScope.launch {
                _uiState.update { it.copy(feedStatus = NewsFeedStatus.Loading) }
                try {
                    val paginationValues = if (resetPage) {
                        resetPage()
                    } else {
                        getOrCreatePaginationValues()
                    }

                    val result = newsRepository.searchNews(
                        query = query,
                        page = paginationValues.currentPage,
                        pageSize = paginationValues.itemsPerPage
                    )

                    _uiState.update {
                        it.copy(
                            feedStatus = NewsFeedStatus.Success,
                            newsList = result.articles
                        )
                    }

                    paginationValuesRepository.update(
                        paginationValues.copy(
                            totalItems = result.totalResults
                        )
                    )
                    _lastCalledRequest = ::searchNews
                } catch (e: IOException) {
                    _uiState.update { it.copy(feedStatus = NewsFeedStatus.Error("Network error")) }
                } catch (e: HttpException) {
                    _uiState.update { it.copy(feedStatus = NewsFeedStatus.Error("Server error")) }
                }
            }
        }
    }

    fun switchPage(pageNumber: Int = 1) {
        viewModelScope.launch {
            val paginationValues = paginationValuesRepository.getById(HomeDestination.route)

            if (paginationValues != null) {
                if (paginationValues.totalPages < pageNumber) return@launch

                paginationValuesRepository.update(paginationValues.copy(currentPage = pageNumber))
            }
            _lastCalledRequest(false)
        }
    }

    fun changeItemsPerPage(itemsPerPage: Short){
        viewModelScope.launch {
            val paginationValues = paginationValuesRepository.getById(HomeDestination.route)

            if (paginationValues != null) {
                paginationValuesRepository.update(paginationValues.copy(itemsPerPage = itemsPerPage))
            }
            _lastCalledRequest(true)
        }
    }

    fun selectNewsItem(newsItem: NewsItem?) {
        _uiState.update { currentState ->
            currentState.copy(selectedNewsItem = newsItem)
        }
    }

    fun updateQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun resetQuery() {
        _uiState.update { it.copy(searchQuery = "") }
        getNews(resetPage = true)
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as NewsApplication)
                val newsRepository = application.container.newsRepository
                val paginationValuesRepository = application.container.paginationValuesRepository
                MainScreenViewModel(
                    newsRepository = newsRepository,
                    paginationValuesRepository = paginationValuesRepository
                )
            }
        }
    }
}
