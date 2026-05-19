package com.portosaber.api.data.db

import org.jetbrains.exposed.sql.ReferenceOption
import org.jetbrains.exposed.sql.Table

object WorkScreenshotsTable : Table("work_screenshots") {
    val workId = reference("work_id", WorksTable.id, onDelete = ReferenceOption.CASCADE)
    val position = integer("position")
    val url = text("url")

    override val primaryKey = PrimaryKey(workId, position)
}
