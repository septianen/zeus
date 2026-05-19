package com.portosaber.api.data.db

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.kotlin.datetime.date

object WorksTable : Table("works") {
    val id = uuid("id")
    val title = text("title")
    val description = text("description")
    val category = text("category")
    val createdDate = date("created_date")
    val thumbnailUrl = text("thumbnail_url").nullable()
    val videoUrl = text("video_url").nullable()

    override val primaryKey = PrimaryKey(id)
}
