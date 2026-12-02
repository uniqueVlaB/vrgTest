package com.example.vrgtest.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.vrgtest.NewsApplication
import com.example.vrgtest.data.db.PaginationValuesRepository
import com.example.vrgtest.data.models.CategoryType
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

data class CategoryUiState(
    val feedStatus: NewsFeedStatus = NewsFeedStatus.Loading,
    val newsList: List<NewsItem> = emptyList(),
    val selectedNewsItem: NewsItem? = null,
    val selectedCategory: CategoryType = CategoryType.General
)

class CategoryScreenViewModel(
    private val newsRepository: NewsRepository,
    private val paginationValuesRepository: PaginationValuesRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoryUiState())
    val uiState: StateFlow<CategoryUiState> = _uiState.asStateFlow()

    val paginationValuesState: StateFlow<PaginationValues> =
        paginationValuesRepository.getByIdStream(CategoryDestination.route)
            .map { it ?: PaginationValues(screenId = CategoryDestination.route) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = PaginationValues(screenId = CategoryDestination.route)
            )

    init {
        getNewsByCategory()
    }

    private suspend fun getOrCreatePaginationValues(): PaginationValues {
        val existing = paginationValuesRepository.getById(CategoryDestination.route)
        if (existing != null) {
            return existing
        }
        val defaultValues = PaginationValues(
            screenId = CategoryDestination.route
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

    fun getNewsByCategory(resetPage: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(feedStatus = NewsFeedStatus.Loading) }
            try {
                val paginationValues = if (resetPage) {
                    resetPage()
                } else {
                    getOrCreatePaginationValues()
                }

                val result = newsRepository.getNewsByCategory(
                    category = _uiState.value.selectedCategory,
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
            } catch (e: IOException) {
                _uiState.update { it.copy(feedStatus = NewsFeedStatus.Error("Network error")) }
            } catch (e: HttpException) {
                _uiState.update { it.copy(feedStatus = NewsFeedStatus.Error("Server error")) }
            }
        }
    }

    fun switchPage(pageNumber: Int = 1) {
        viewModelScope.launch {
            val paginationValues = paginationValuesRepository.getById(CategoryDestination.route)

            if (paginationValues != null) {
                if (paginationValues.totalPages < pageNumber) return@launch

                paginationValuesRepository.update(paginationValues.copy(currentPage = pageNumber))
            }
            getNewsByCategory()
        }
    }

    fun selectNewsItem(newsItem: NewsItem?) {
        _uiState.update { currentState ->
            currentState.copy(selectedNewsItem = newsItem)
        }
    }

    fun selectCategory(category: CategoryType) {
        _uiState.update { currentState ->
            currentState.copy(selectedCategory = category)
        }
    }

    fun changeItemsPerPage(itemsPerPage: Short){
        viewModelScope.launch {
            val paginationValues = paginationValuesRepository.getById(CategoryDestination.route)

            if (paginationValues != null) {
                paginationValuesRepository.update(paginationValues.copy(itemsPerPage = itemsPerPage))
            }
            getNewsByCategory(true)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as NewsApplication)
                val newsRepository = application.container.newsRepository
                val paginationValuesRepository = application.container.paginationValuesRepository
                CategoryScreenViewModel(
                    newsRepository = newsRepository,
                    paginationValuesRepository = paginationValuesRepository
                )
            }
        }
    }
}
