package com.portosaber.api.routes.dto

import com.portosaber.api.domain.model.Category
import kotlinx.serialization.Serializable

@Serializable
data class CategoriesDto(val categories: List<CategoryCountDto>)

@Serializable
data class CategoryCountDto(
    val value: String,
    val label: String,
    val count: Long,
)

fun Map<Category, Long>.toCategoriesDto() = CategoriesDto(
    categories = Category.entries.map { cat ->
        CategoryCountDto(
            value = cat.name,
            label = cat.label,
            count = getOrDefault(cat, 0L),
        )
    },
)
