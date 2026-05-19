package com.portosaber.api.routes

import com.portosaber.api.domain.model.Category
import com.portosaber.api.domain.model.SortField
import com.portosaber.api.domain.model.SortSpec
import com.portosaber.api.domain.model.WorkQuery
import com.portosaber.api.domain.repository.WorkRepository
import com.portosaber.api.routes.dto.toCategoriesDto
import com.portosaber.api.routes.dto.toDto
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.uri
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.route
import kotlinx.datetime.LocalDate
import java.util.UUID

class ValidationException(val errors: Map<String, String>) : Exception("Validation failed")
class NotFoundException(message: String = "Not found") : Exception(message)

fun Route.worksRoutes(repo: WorkRepository) {
    route("/api/v1") {
        get("/works") {
            val query = parseWorkQuery(call.request.queryParameters)
            val page = repo.list(query)
            call.respond(page.toDto(query))
        }

        get("/works/{id}") {
            val id = call.parameters["id"]
                ?.let { runCatching { UUID.fromString(it) }.getOrNull() }
                ?: throw ValidationException(mapOf("id" to "must be a valid UUID"))
            val work = repo.findById(id) ?: throw NotFoundException()
            call.respond(work.toDto())
        }

        get("/categories") {
            call.respond(repo.countByCategory().toCategoriesDto())
        }
    }

    get("/healthz") {
        call.respond(mapOf("status" to "ok"))
    }
}

private fun parseWorkQuery(params: io.ktor.http.Parameters): WorkQuery {
    val errors = mutableMapOf<String, String>()

    val categories = params.getAll("category").orEmpty().mapNotNull { raw ->
        Category.fromString(raw) ?: run {
            errors["category"] =
                "unknown value '$raw'; allowed: ${Category.entries.joinToString { it.name }}"
            null
        }
    }

    val from = params["from"]?.let { raw ->
        runCatching { LocalDate.parse(raw) }.getOrElse {
            errors["from"] = "must be a valid date in YYYY-MM-DD format"
            null
        }
    }

    val to = params["to"]?.let { raw ->
        runCatching { LocalDate.parse(raw) }.getOrElse {
            errors["to"] = "must be a valid date in YYYY-MM-DD format"
            null
        }
    }

    if (from != null && to != null && from > to) {
        errors["from"] = "'from' must not be after 'to'"
    }

    val sort = params["sort"]
        ?.split(",")
        ?.filter { it.isNotBlank() }
        ?.map { token ->
            val desc = token.startsWith("-")
            val name = if (desc) token.removePrefix("-") else token
            SortField.fromString(name)
                ?.let { SortSpec(it, desc) }
                ?: run {
                    errors["sort"] =
                        "unknown field '$name'; allowed: ${SortField.entries.joinToString { it.queryName }}"
                    null
                }
        }
        ?.filterNotNull()
        ?: listOf(SortSpec(SortField.CREATED_DATE, desc = true))

    val pageSize = params["pageSize"]?.toIntOrNull()?.coerceIn(1, 100) ?: 20
    val page = params["page"]?.toIntOrNull()?.coerceAtLeast(1) ?: 1

    if (errors.isNotEmpty()) throw ValidationException(errors)

    val q = params["q"]?.trim()?.takeIf { it.isNotEmpty() }

    return WorkQuery(
        categories = categories,
        q = q,
        from = from,
        to = to,
        sort = sort.ifEmpty { listOf(SortSpec(SortField.CREATED_DATE, desc = true)) },
        page = page,
        pageSize = pageSize,
    )
}
