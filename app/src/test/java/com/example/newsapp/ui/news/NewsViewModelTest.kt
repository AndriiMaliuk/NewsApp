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
            createArticle("News 1"),
            createArticle("News 2")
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
            createArticle("Kotlin 1"),
            createArticle("Kotlin 2")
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
            createArticle("Kotlin 1"),
            createArticle("Kotlin 2")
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
            createArticle("Kotlin 1"),
            createArticle("Kotlin 2")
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
            createArticle("Kotlin 1"),
            createArticle("Kotlin 2")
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

    private fun createArticle(title: String): Article {
        return Article(
            title = title,
            author = "Test author",
            description = "Test description",
            url = "https://example.com/article",
            imageUrl = "https://example.com/image.jpg",
            publishedAt = "2026-12-04T10:00:00Z",
            sourceName = "Test source"
        )
    }
}