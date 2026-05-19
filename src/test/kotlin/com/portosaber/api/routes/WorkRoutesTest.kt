package com.portosaber.api.routes

import com.portosaber.api.domain.model.Category
import com.portosaber.api.domain.model.Page
import com.portosaber.api.domain.model.Work
import com.portosaber.api.domain.model.WorkQuery
import com.portosaber.api.domain.repository.WorkRepository
import com.portosaber.api.plugins.configureRouting
import com.portosaber.api.plugins.configureSerialization
import com.portosaber.api.plugins.configureStatusPages
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import kotlinx.datetime.LocalDate
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WorkRoutesTest {

    private val workId = UUID.fromString("f5b3a1c0-0000-0000-0000-000000000001")

    private val sampleWork = Work(
        id = workId,
        title = "Test Painting",
        description = "A test description",
        category = Category.PAINTING,
        createdDate = LocalDate(2025, 8, 12),
        thumbnailUrl = null,
        videoUrl = null,
        screenshotUrls = emptyList(),
    )

    private val fakeRepo = object : WorkRepository {
        override fun list(query: WorkQuery) =
            Page(data = listOf(sampleWork), page = 1, pageSize = 20, total = 1)

        override fun findById(id: UUID): Work? =
            if (id == workId) sampleWork else null

        override fun countByCategory(): Map<Category, Long> =
            mapOf(Category.PAINTING to 1L)
    }

    private fun testApp(block: suspend io.ktor.server.testing.ApplicationTestBuilder.() -> Unit) =
        testApplication {
            application {
                configureSerialization()
                configureStatusPages()
                configureRouting(fakeRepo)
            }
            block()
        }

    @Test
    fun `GET works returns 200 with data`() = testApp {
        val response = client.get("/api/v1/works")
        assertEquals(HttpStatusCode.OK, response.status)
    }

    @Test
    fun `GET works by id returns 200`() = testApp {
        val response = client.get("/api/v1/works/$workId")
        assertEquals(HttpStatusCode.OK, response.status)
    }

    @Test
    fun `GET works by unknown id returns 404`() = testApp {
        val response = client.get("/api/v1/works/00000000-0000-0000-0000-000000000000")
        assertEquals(HttpStatusCode.NotFound, response.status)
    }

    @Test
    fun `GET works with invalid UUID returns 400`() = testApp {
        val response = client.get("/api/v1/works/not-a-uuid")
        assertEquals(HttpStatusCode.BadRequest, response.status)
    }

    @Test
    fun `GET works with unknown category returns 400`() = testApp {
        val response = client.get("/api/v1/works?category=UNKNOWN")
        assertEquals(HttpStatusCode.BadRequest, response.status)
    }

    @Test
    fun `GET works with invalid sort field returns 400`() = testApp {
        val response = client.get("/api/v1/works?sort=rating")
        assertEquals(HttpStatusCode.BadRequest, response.status)
    }

    @Test
    fun `GET works with invalid date format returns 400`() = testApp {
        val response = client.get("/api/v1/works?from=not-a-date")
        assertEquals(HttpStatusCode.BadRequest, response.status)
    }

    @Test
    fun `GET works with from after to returns 400`() = testApp {
        val response = client.get("/api/v1/works?from=2025-12-31&to=2025-01-01")
        assertEquals(HttpStatusCode.BadRequest, response.status)
    }

    @Test
    fun `GET categories returns 200`() = testApp {
        val response = client.get("/api/v1/categories")
        assertEquals(HttpStatusCode.OK, response.status)
    }

    @Test
    fun `GET healthz returns 200`() = testApp {
        val response = client.get("/healthz")
        assertEquals(HttpStatusCode.OK, response.status)
    }
}
