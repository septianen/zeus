package com.portosaber.api.config

import io.ktor.server.config.ApplicationConfig

data class AppConfig(val database: DatabaseConfig)

data class DatabaseConfig(
    val url: String,
    val user: String,
    val password: String,
    val driver: String,
    val maximumPoolSize: Int,
)

fun ApplicationConfig.toAppConfig(): AppConfig {
    val db = config("database")
    return AppConfig(
        database = DatabaseConfig(
            url = db.property("url").getString(),
            user = db.property("user").getString(),
            password = db.property("password").getString(),
            driver = db.property("driver").getString(),
            maximumPoolSize = db.propertyOrNull("pool.maximumPoolSize")?.getString()?.toInt() ?: 10,
        ),
    )
}
