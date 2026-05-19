package com.portosaber.api.routes.dto

import kotlinx.serialization.Serializable

@Serializable
data class ErrorDto(
    val error: String,
    val details: Map<String, String> = emptyMap(),
)
