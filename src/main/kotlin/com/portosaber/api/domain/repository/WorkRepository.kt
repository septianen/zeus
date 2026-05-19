package com.portosaber.api.domain.repository

import com.portosaber.api.domain.model.Category
import com.portosaber.api.domain.model.Page
import com.portosaber.api.domain.model.Work
import com.portosaber.api.domain.model.WorkQuery
import java.util.UUID

interface WorkRepository {
    fun list(query: WorkQuery): Page<Work>
    fun findById(id: UUID): Work?
    fun countByCategory(): Map<Category, Long>
}
