package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "expenses",
    indices = [
        Index(value = ["dateMillis"]),
        Index(value = ["tagsRaw"])
    ]
)
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val amount: Double,
    val note: String,
    val dateMillis: Long,
    val tagsRaw: String = "" // Comma-separated list of tags e.g. "চকলেট,খেলনা"
) {
    fun getTagsList(): List<String> {
        if (tagsRaw.isBlank()) return emptyList()
        return tagsRaw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }

    companion object {
        fun createTagsString(tags: List<String>): String {
            return tags.map { it.trim().removePrefix("#") }.filter { it.isNotEmpty() }.distinct().joinToString(",")
        }
    }
}
