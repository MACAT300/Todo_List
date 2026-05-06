package com.example.casestudy.mockDatas

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.casestudy.models.TodoEntity

// TodoDatabase：Room database 的主要 class
// entities 表示这个 database 里面有什么 table
@Database(
    entities = [TodoEntity::class],
    version = 1
)

// 告诉 Room 使用 Converters 来转换特殊类型，例如 ToDoStatus
@TypeConverters(Converters::class)
abstract class TodoDatabase : RoomDatabase() {

    // 让其他地方可以使用 TodoDao 来操作 database
    abstract fun todoDao(): TodoDao

    companion object {

        // INSTANCE 用来保存 database，只创建一次
        @Volatile
        private var INSTANCE: TodoDatabase? = null

        // 获取 database，如果还没有创建就创建一个
        fun getDatabase(context: Context): TodoDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TodoDatabase::class.java,
                    "todo_database"
                ).build()

                INSTANCE = instance
                instance
            }
        }
    }
}