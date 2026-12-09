package com.example.newsapp.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert

@Dao
interface ArticleDao {
    @Upsert
    suspend fun insertArticles(articles: List<ArticleEntity>)

    @Upsert
    suspend fun insertPage(page: CachedPageEntity)

    @Upsert
    suspend fun insertPageArticles(
        articles: List<CachedPageArticleEntity>
    )

    @Query("""
    DELETE FROM cached_page_articles
    WHERE requestKey = :requestKey
    AND page = :page
    AND pageSize = :pageSize
""")
    suspend fun deletePageArticles(
        requestKey: String,
        page: Int,
        pageSize: Int
    )

    @Transaction
    suspend fun savePage(
        page: CachedPageEntity,
        articles: List<ArticleEntity>
    ) {
        insertArticles(articles)

        insertPage(page)

        deletePageArticles(
            page.requestKey,
            page.page,
            page.pageSize
        )

        val pageArticles = articles.mapIndexed { index, article ->
            CachedPageArticleEntity(
                requestKey = page.requestKey,
                page = page.page,
                pageSize = page.pageSize,
                position = index,
                articleUrl = article.url
            )
        }

        insertPageArticles(pageArticles)
    }

    @Query("""
    SELECT * FROM cached_pages
    WHERE requestKey = :requestKey
    AND page = :page
    AND pageSize = :pageSize
""")
    suspend fun getPage(
        requestKey: String,
        page: Int,
        pageSize: Int
    ): CachedPageEntity?

    @Query("""
    SELECT a.* FROM articles AS a
    INNER JOIN cached_page_articles AS c
    ON a.url = c.articleUrl
    WHERE c.requestKey = :requestKey
    AND c.page = :page
    AND c.pageSize = :pageSize
    ORDER BY c.position ASC
""")
    suspend fun getPageArticles(
        requestKey: String,
        page: Int,
        pageSize: Int
    ): List<ArticleEntity>

    @Transaction
    suspend fun getCachedPage(
        requestKey: String,
        page: Int,
        pageSize: Int
    ): CachedPage? {

        val cachedPage = getPage(
            requestKey,
            page,
            pageSize
        ) ?: return null

        val articles = getPageArticles(
            requestKey,
            page,
            pageSize
        )

        return CachedPage(
            articles = articles,
            totalResults = cachedPage.totalResults
        )
    }
}