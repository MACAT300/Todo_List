package com.example.casestudy.mockDatas

import androidx.room.TypeConverter
import com.example.casestudy.models.ToDoStatus

// Converters：负责帮 Room 转换 ToDoStatus enum 和 String
class Converters {

    // 把 ToDoStatus 转成 String 存进 database
    @TypeConverter
    fun fromStatus(status: ToDoStatus): String {
        return status.name
    }

    // 把 database 里面的 String 转回 ToDoStatus
    @TypeConverter
    fun toStatus(status: String): ToDoStatus {
        return ToDoStatus.valueOf(status)
    }
}