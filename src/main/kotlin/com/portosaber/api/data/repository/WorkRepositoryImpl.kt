package com.portosaber.api.data.repository

import com.portosaber.api.data.db.WorkScreenshotsTable
import com.portosaber.api.data.db.WorksTable
import com.portosaber.api.domain.model.Category
import com.portosaber.api.domain.model.Page
import com.portosaber.api.domain.model.SortField
import com.portosaber.api.domain.model.Work
import com.portosaber.api.domain.model.WorkQuery
import com.portosaber.api.domain.repository.WorkRepository
import org.jetbrains.exposed.sql.Op
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.UpperCase
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.or
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import java.util.UUID
import javax.sql.DataSource

class WorkRepositoryImpl(private val dataSource: DataSource) : WorkRepository {

    override fun list(query: WorkQuery): Page<Work> = transaction {
        val conditions = buildConditions(query)

        val total = buildQuery(conditions).count()

        val rows = buildQuery(conditions).apply {
            for (spec in query.sort) {
                val column = when (spec.field) {
                    SortField.CREATED_DATE -> WorksTable.createdDate
                    SortField.TITLE -> WorksTable.title
                }
                orderBy(column, if (spec.desc) SortOrder.DESC else SortOrder.ASC)
            }
            orderBy(WorksTable.id, SortOrder.ASC)
            limit(query.pageSize)
            offset(((query.page - 1) * query.pageSize).toLong())
        }.toList()

        val workIds = rows.map { it[WorksTable.id] }
        val screenshotMap = WorkScreenshotsTable
            .selectAll()
            .where { WorkScreenshotsTable.workId inList workIds }
            .orderBy(WorkScreenshotsTable.workId to SortOrder.ASC, WorkScreenshotsTable.position to SortOrder.ASC)
            .groupBy({ it[WorkScreenshotsTable.workId] }, { it[WorkScreenshotsTable.url] })

        val works = rows.map { row ->
            Work(
                id = row[WorksTable.id],
                title = row[WorksTable.title],
                description = row[WorksTable.description],
                category = Category.valueOf(row[WorksTable.category]),
                createdDate = row[WorksTable.createdDate],
                thumbnailUrl = row[WorksTable.thumbnailUrl],
                videoUrl = row[WorksTable.videoUrl],
                screenshotUrls = screenshotMap[row[WorksTable.id]] ?: emptyList(),
            )
        }

        Page(data = works, page = query.page, pageSize = query.pageSize, total = total)
    }

    override fun findById(id: UUID): Work? = transaction {
        val row = WorksTable.selectAll().where { WorksTable.id eq id }.singleOrNull() ?: return@transaction null

        val screenshots = WorkScreenshotsTable
            .selectAll()
            .where { WorkScreenshotsTable.workId eq id }
            .orderBy(WorkScreenshotsTable.position)
            .map { it[WorkScreenshotsTable.url] }

        Work(
            id = row[WorksTable.id],
            title = row[WorksTable.title],
            description = row[WorksTable.description],
            category = Category.valueOf(row[WorksTable.category]),
            createdDate = row[WorksTable.createdDate],
            thumbnailUrl = row[WorksTable.thumbnailUrl],
            videoUrl = row[WorksTable.videoUrl],
            screenshotUrls = screenshots,
        )
    }

    override fun countByCategory(): Map<Category, Long> = transaction {
        Category.entries.associateWith { cat ->
            WorksTable.selectAll().where { WorksTable.category eq cat.name }.count()
        }
    }

    private fun buildQuery(conditions: Op<Boolean>?) =
        if (conditions != null) WorksTable.selectAll().where { conditions }
        else WorksTable.selectAll()

    private fun buildConditions(query: WorkQuery): Op<Boolean>? {
        val hasConditions = query.categories.isNotEmpty() ||
            query.q != null || query.from != null || query.to != null
        if (!hasConditions) return null

        return Op.build {
            val parts = mutableListOf<Op<Boolean>>()

            if (query.categories.isNotEmpty()) {
                parts += WorksTable.category inList query.categories.map { it.name }
            }
            query.q?.let { q ->
                val upper = q.uppercase()
                parts += (UpperCase(WorksTable.title) like "%$upper%") or
                    (UpperCase(WorksTable.description) like "%$upper%")
            }
            query.from?.let { parts += WorksTable.createdDate greaterEq it }
            query.to?.let { parts += WorksTable.createdDate lessEq it }

            parts.reduce { a, b -> a and b }
        }
    }
}
