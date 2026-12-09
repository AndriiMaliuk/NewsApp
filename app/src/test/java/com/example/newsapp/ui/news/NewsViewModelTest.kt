package com.example.newsapp.ui.news

import androidx.lifecycle.viewModelScope
import com.example.newsapp.domain.model.Article
import com.example.newsapp.fake.FakeNewsRepository
import junit.framework.TestCase.assertFalse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.assertNotNull
import org.junit.jupiter.api.assertNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import com.example.newsapp.ui.NewsEffect


@OptIn(ExperimentalCoroutinesApi::class)
class NewsViewModelTest {

    private lateinit var repository: FakeNewsRepository
    private lateinit var viewModel: NewsViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        repository = FakeNewsRepository()
        viewModel = NewsViewModel(repository)
    }

    @After
    fun tearDown() {
        viewModel.viewModelScope.cancel()
        Dispatchers.resetMain()
    }

    @Test
    fun shouldShowLoadingDuringRequest() = runTest {
        // Arrange
        repository.delayMillis = 5000L

        // Act
        viewModel.onIntent(NewsIntent.LoadNews)

        testScheduler.runCurrent()

        // Assert
        assertTrue(viewModel.uiState.value.isLoading)

        testScheduler.advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun shouldLoadNewsSuccessfully() = runTest {
        // Arrange
        val expectedArticles = listOf(
            createArticle(title = "News 1", url = "https://news1/"),
            createArticle("News 2", url = "https://news2/")
        )

        repository.articles = expectedArticles

        // Act
        viewModel.onIntent(NewsIntent.LoadNews)
        testScheduler.advanceUntilIdle()

        // Assert
        assertEquals(expectedArticles, viewModel.uiState.value.articles)
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun shouldHandleNetworkError() = runTest {
        // Arrange
        repository.shouldThrowError = true

        // Act
        viewModel.onIntent(NewsIntent.LoadNews)
        testScheduler.advanceUntilIdle()

        // Assert
        assertNotNull(viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.isLoading)
        assertTrue(viewModel.uiState.value.articles.isEmpty())
    }

    @Test
    fun shouldHandleEmptyNewsList() = runTest {
        // Act
        viewModel.onIntent(NewsIntent.LoadNews)
        testScheduler.advanceUntilIdle()

        // Assert
        assertTrue(viewModel.uiState.value.articles.isEmpty())
        assertNull(viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.isLoading)

    }

    @Test
    fun shouldSearchNewsByQuery() = runTest {
        // Arrange
        val expectedArticles = listOf<Article>(
            createArticle("Kotlin 1", url = "https://news1/"),
            createArticle("Kotlin 2", url = "https://news2/")
        )
        repository.articles = expectedArticles

        // Act
        viewModel.onIntent(NewsIntent.QueryChanged("Kotlin"))
        viewModel.onIntent(NewsIntent.SearchNews)
        testScheduler.advanceUntilIdle()

        // Assert
        assertEquals("Kotlin", viewModel.uiState.value.query)
        assertEquals(expectedArticles, viewModel.uiState.value.articles)
        assertEquals("Kotlin", repository.lastQuery)
        assertEquals(1, repository.searchCallCount)
        assertNull(viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun shouldLoadNewsWhenCategoryChanged() = runTest {
        // Arrange
        val expectedArticles = listOf<Article>(
            createArticle("Kotlin 1", url = "https://news1/"),
            createArticle("Kotlin 2", url = "https://news2/")
        )
        repository.articles = expectedArticles

        // Act
        viewModel.onIntent(NewsIntent.CategoryChanged("sports"))
        testScheduler.advanceUntilIdle()

        // Assert
        assertEquals("sports", viewModel.uiState.value.category)
        assertEquals("sports", repository.lastCategory)
        assertEquals("us", repository.lastCountry)
        assertEquals(expectedArticles, viewModel.uiState.value.articles)
        assertNull(viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun shouldRetryLastFailedSearch() = runTest {
        // Arrange
        repository.shouldThrowError = true

        // Act
        viewModel.onIntent(NewsIntent.QueryChanged("Java"))
        viewModel.onIntent(NewsIntent.SearchNews)
        testScheduler.advanceUntilIdle()

        // Assert
        assertNotNull(viewModel.uiState.value.error)
        assertEquals(1, repository.searchCallCount)
        assertEquals("Java", repository.lastQuery)

        // Arrange
        repository.shouldThrowError = false
        val expectedArticles = listOf<Article>(
            createArticle("Kotlin 1", url = "https://news1/"),
            createArticle("Kotlin 2", url = "https://news2/")
        )
        repository.articles = expectedArticles
        viewModel.onIntent(NewsIntent.QueryChanged("Kotlin"))

        // Act
        viewModel.onIntent(NewsIntent.Retry)
        testScheduler.advanceUntilIdle()

        // Assert
        assertEquals(2, repository.searchCallCount)
        assertEquals("Java", repository.lastQuery)
        assertEquals("Kotlin", viewModel.uiState.value.query)
        assertEquals(expectedArticles, viewModel.uiState.value.articles)
        assertNull(viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun shouldCancelPreviousSearch() = runTest {
        testScheduler.advanceUntilIdle()

        // Arrange
        repository.delayMillis = 5000L

        // Act
        viewModel.onIntent(NewsIntent.QueryChanged("Java"))
        viewModel.onIntent(NewsIntent.SearchNews)

        testScheduler.runCurrent()

        testScheduler.advanceTimeBy(1000L)

        // Arrange
        repository.delayMillis = 2000L
        val expectedArticles = listOf<Article>(
            createArticle("Kotlin 1", url = "https://news1/"),
            createArticle("Kotlin 2", url = "https://news2/")
        )
        repository.articles = expectedArticles
        viewModel.onIntent(NewsIntent.QueryChanged("Kotlin"))

        viewModel.onIntent(NewsIntent.SearchNews)

        testScheduler.runCurrent()

        assertEquals(1, repository.cancelledCallCount)
        assertTrue(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.error)

        testScheduler.advanceUntilIdle()

        // Assert
        assertEquals("Kotlin", viewModel.uiState.value.query)
        assertEquals(2, repository.searchCallCount)
        assertEquals(expectedArticles, viewModel.uiState.value.articles)
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun shouldEmitOpenArticleEffect() = runTest {
        // Arrange
        val article = createArticle("Test news")

        // Act
        viewModel.onIntent(NewsIntent.ArticleClicked(article))

        testScheduler.runCurrent()

        val effect = withTimeout(1000L) {
            viewModel.effect.first()
        }

        // Assert
        assertTrue(effect is NewsEffect.OpenArticle)
        val openArticleEffect = effect as NewsEffect.OpenArticle
        assertEquals(article.url, openArticleEffect.url)
    }

    @Test
    fun shouldAppendNextPageWithoutDuplicateUrls() = runTest {
        // Arrange
        val firstPage = createPage(1..20)
        repository.articles = firstPage
        repository.totalResults = 40

        // Act
        viewModel.onIntent(NewsIntent.LoadNews)
        testScheduler.advanceUntilIdle()

        val secondPage = createPage(20..39)
        repository.articles = secondPage
        viewModel.onIntent(NewsIntent.LoadNextPage)
        testScheduler.advanceUntilIdle()

        // Assert
        val state = viewModel.uiState.value
        assertEquals(firstPage + secondPage.drop(1), state.articles)
        assertEquals(2, state.currentPage)
        assertEquals(2, repository.lastPage)
        assertEquals(20, repository.lastPageSize)
        assertFalse(state.isLoadingMore)
        assertNull(state.paginationError)
    }

    @Test
    fun shouldIgnoreRepeatedLoadNextPageWhileLoading() = runTest {
        // Arrange
        val firstPage = createPage(1..20)
        repository.articles = firstPage
        repository.totalResults = 60
        viewModel.onIntent(NewsIntent.LoadNews)
        testScheduler.advanceUntilIdle()
        val initialCallCount = repository.headlinesCallCount

        // Act
        repository.articles = createPage(21..40)
        repository.delayMillis = 1000L
        viewModel.onIntent(NewsIntent.LoadNextPage)
        viewModel.onIntent(NewsIntent.LoadNextPage)
        testScheduler.runCurrent()
        viewModel.onIntent(NewsIntent.LoadNextPage)
        testScheduler.runCurrent()

        // Assert
        assertEquals(initialCallCount + 1, repository.headlinesCallCount)
        assertEquals(2, repository.lastPage)
        assertTrue(viewModel.uiState.value.isLoadingMore)
        assertEquals(firstPage, viewModel.uiState.value.articles)

        testScheduler.advanceUntilIdle()
        assertEquals(initialCallCount + 1, repository.headlinesCallCount)
        assertEquals(0, repository.cancelledCallCount)
        assertEquals(createPage(1..40), viewModel.uiState.value.articles)
        assertFalse(viewModel.uiState.value.isLoadingMore)
    }

    @Test
    fun shouldRetryFailedNextPageWithOriginalSearchQuery() = runTest {
        // Arrange
        testScheduler.advanceUntilIdle()
        val firstPage = createPage(1..20)
        repository.articles = firstPage
        repository.totalResults = 40

        // Act
        viewModel.onIntent(NewsIntent.QueryChanged("Java"))
        viewModel.onIntent(NewsIntent.SearchNews)
        testScheduler.advanceUntilIdle()

        repository.shouldThrowError = true
        viewModel.onIntent(NewsIntent.LoadNextPage)
        testScheduler.advanceUntilIdle()

        // Assert
        val failedState = viewModel.uiState.value
        assertEquals(firstPage, failedState.articles)
        assertEquals(1, failedState.currentPage)
        assertNotNull(failedState.paginationError)
        assertNull(failedState.error)
        assertFalse(failedState.isLoadingMore)

        // Act
        viewModel.onIntent(NewsIntent.LoadNextPage)
        testScheduler.advanceUntilIdle()
        assertEquals(2, repository.searchCallCount)

        repository.shouldThrowError = false
        repository.articles = createPage(21..40)
        viewModel.onIntent(NewsIntent.QueryChanged("Kotlin"))
        viewModel.onIntent(NewsIntent.Retry)
        testScheduler.advanceUntilIdle()

        // Assert
        assertEquals(3, repository.searchCallCount)
        assertEquals("Java", repository.lastQuery)
        assertEquals(2, repository.lastPage)
        assertEquals("Kotlin", viewModel.uiState.value.query)
        assertEquals(createPage(1..40), viewModel.uiState.value.articles)
        assertEquals(2, viewModel.uiState.value.currentPage)
        assertNull(viewModel.uiState.value.paginationError)
    }

    @Test
    fun shouldStopPaginationAfterEmptyPage() = runTest {
        // Arrange
        val firstPage = createPage(1..20)
        repository.articles = firstPage
        repository.totalResults = 100

        // Act
        viewModel.onIntent(NewsIntent.LoadNews)
        testScheduler.advanceUntilIdle()
        val initialCallCount = repository.headlinesCallCount

        repository.articles = emptyList()
        viewModel.onIntent(NewsIntent.LoadNextPage)
        testScheduler.advanceUntilIdle()

        // Assert
        assertTrue(viewModel.uiState.value.endReached)
        assertEquals(firstPage, viewModel.uiState.value.articles)
        assertEquals(2, viewModel.uiState.value.currentPage)

        viewModel.onIntent(NewsIntent.LoadNextPage)
        testScheduler.advanceUntilIdle()
        assertEquals(initialCallCount + 1, repository.headlinesCallCount)
    }

    @Test
    fun shouldStopPaginationWhenTotalResultsReached() = runTest {
        // Arrange
        repository.articles = createPage(1..20)
        repository.totalResults = 21

        // Act
        viewModel.onIntent(NewsIntent.LoadNews)
        testScheduler.advanceUntilIdle()
        val initialCallCount = repository.headlinesCallCount
        assertFalse(viewModel.uiState.value.endReached)

        repository.articles = createPage(21..21)
        viewModel.onIntent(NewsIntent.LoadNextPage)
        testScheduler.advanceUntilIdle()

        // Assert
        assertEquals(createPage(1..21), viewModel.uiState.value.articles)
        assertTrue(viewModel.uiState.value.endReached)
        viewModel.onIntent(NewsIntent.LoadNextPage)
        testScheduler.advanceUntilIdle()
        assertEquals(initialCallCount + 1, repository.headlinesCallCount)
    }

    private fun createPage(ids: IntRange): List<Article> = ids.map { id ->
        createArticle("News $id", "https://example.com/articles/$id")
    }

    private fun createArticle(title: String, url: String = "https://news1/"): Article {
        return Article(
            title = title,
            author = "Test author",
            description = "Test description",
            url = url,
            imageUrl = "https://example.com/image.jpg",
            publishedAt = "2026-12-04T10:00:00Z",
            sourceName = "Test source"
        )
    }
}
