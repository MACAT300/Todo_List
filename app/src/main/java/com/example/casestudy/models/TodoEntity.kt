package com.example.casestudy.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "todos")
data class TodoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String,
    val meaning: String?,
    val synonyms: String?,
    val details: String,
    val status: ToDoStatus
)