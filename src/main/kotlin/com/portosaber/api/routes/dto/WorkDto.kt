package com.portosaber.api.routes.dto

import com.portosaber.api.domain.model.Work
import kotlinx.serialization.Serializable

@Serializable
data class WorkDto(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val createdDate: String,
    val thumbnailUrl: String?,
    val videoUrl: String?,
    val screenshotUrls: List<String>,
)

fun Work.toDto() = WorkDto(
    id = id.toString(),
    title = title,
    description = description,
    category = category.name,
    createdDate = createdDate.toString(),
    thumbnailUrl = thumbnailUrl,
    videoUrl = videoUrl,
    screenshotUrls = screenshotUrls,
)
