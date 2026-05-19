package com.portosaber.api.plugins

import com.portosaber.api.routes.NotFoundException
import com.portosaber.api.routes.ValidationException
import com.portosaber.api.routes.dto.ErrorDto
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.response.respond

fun Application.configureStatusPages() {
    install(StatusPages) {
        exception<ValidationException> { call, cause ->
            call.respond(HttpStatusCode.BadRequest, ErrorDto("invalid_query", cause.errors))
        }
        exception<NotFoundException> { call, _ ->
            call.respond(HttpStatusCode.NotFound, ErrorDto("not_found"))
        }
        exception<Throwable> { call, cause ->
            call.application.environment.log.error("Unhandled exception", cause)
            call.respond(
                HttpStatusCode.InternalServerError,
                ErrorDto("internal_error", mapOf("message" to (cause.message ?: "Unknown error"))),
            )
        }
    }
}
