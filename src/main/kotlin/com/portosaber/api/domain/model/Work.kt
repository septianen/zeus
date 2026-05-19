package com.portosaber.api.domain.model

import kotlinx.datetime.LocalDate
import java.util.UUID

data class Work(
    val id: UUID,
    val title: String,
    val description: String,
    val category: Category,
    val createdDate: LocalDate,
    val thumbnailUrl: String?,
    val videoUrl: String?,
    val screenshotUrls: List<String>,
)
