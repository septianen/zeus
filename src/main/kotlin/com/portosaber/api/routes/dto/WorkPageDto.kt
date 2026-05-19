package com.portosaber.api.routes.dto

import com.portosaber.api.domain.model.Page
import com.portosaber.api.domain.model.SortSpec
import com.portosaber.api.domain.model.WorkQuery
import kotlinx.serialization.Serializable

@Serializable
data class WorkPageDto(
    val data: List<WorkDto>,
    val page: Int,
    val pageSize: Int,
    val total: Long,
    val totalPages: Int,
    val sort: List<String>,
    val filters: FiltersDto,
)

@Serializable
data class FiltersDto(
    val category: List<String>,
    val q: String?,
    val from: String?,
    val to: String?,
)

fun Page<com.portosaber.api.domain.model.Work>.toDto(query: WorkQuery) = WorkPageDto(
    data = data.map { it.toDto() },
    page = page,
    pageSize = pageSize,
    total = total,
    totalPages = totalPages,
    sort = query.sort.map { it.toQueryString() },
    filters = FiltersDto(
        category = query.categories.map { it.name },
        q = query.q,
        from = query.from?.toString(),
        to = query.to?.toString(),
    ),
)

private fun SortSpec.toQueryString() = if (desc) "-${field.queryName}" else field.queryName
