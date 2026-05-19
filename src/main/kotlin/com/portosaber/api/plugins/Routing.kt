package com.portosaber.api.plugins

import com.portosaber.api.domain.repository.WorkRepository
import com.portosaber.api.routes.worksRoutes
import io.ktor.server.application.Application
import io.ktor.server.routing.routing

fun Application.configureRouting(workRepo: WorkRepository) {
    routing {
        worksRoutes(workRepo)
    }
}
