package com.portosaber.api.domain.model

import kotlinx.datetime.LocalDate

data class WorkQuery(
    val categories: List<Category> = emptyList(),
    val q: String? = null,
    val from: LocalDate? = null,
    val to: LocalDate? = null,
    val sort: List<SortSpec> = listOf(SortSpec(SortField.CREATED_DATE, desc = true)),
    val page: Int = 1,
    val pageSize: Int = 20,
)

data class SortSpec(val field: SortField, val desc: Boolean)

enum class SortField(val queryName: String) {
    CREATED_DATE("createdDate"),
    TITLE("title");

    companion object {
        fun fromString(value: String): SortField? =
            entries.firstOrNull { it.queryName.equals(value, ignoreCase = true) }
    }
}
