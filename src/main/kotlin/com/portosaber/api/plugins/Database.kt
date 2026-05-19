package com.portosaber.api.plugins

import com.portosaber.api.config.AppConfig
import com.portosaber.api.data.db.DatabaseFactory
import io.ktor.server.application.Application
import org.jetbrains.exposed.sql.Database

fun Application.configureDatabase(appConfig: AppConfig): javax.sql.DataSource {
    val dataSource = DatabaseFactory.init(appConfig.database)
    Database.connect(dataSource)
    return dataSource
}
