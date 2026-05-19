package com.portosaber.api.domain.model

import kotlin.math.ceil

data class Page<T>(
    val data: List<T>,
    val page: Int,
    val pageSize: Int,
    val total: Long,
) {
    val totalPages: Int = if (total == 0L) 1 else ceil(total.toDouble() / pageSize).toInt()
}
