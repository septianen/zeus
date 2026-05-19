package com.portosaber.api

import com.portosaber.api.config.toAppConfig
import com.portosaber.api.data.repository.WorkRepositoryImpl
import com.portosaber.api.plugins.configureCORS
import com.portosaber.api.plugins.configureDatabase
import com.portosaber.api.plugins.configureMonitoring
import com.portosaber.api.plugins.configureRouting
import com.portosaber.api.plugins.configureSerialization
import com.portosaber.api.plugins.configureStatusPages
import io.ktor.server.application.Application
import io.ktor.server.netty.EngineMain

fun main(args: Array<String>) = EngineMain.main(args)

fun Application.module() {
    val appConfig = environment.config.toAppConfig()
    val dataSource = configureDatabase(appConfig)
    val workRepo = WorkRepositoryImpl(dataSource)

    configureSerialization()
    configureStatusPages()
    configureCORS()
    configureMonitoring()
    configureRouting(workRepo)
}
