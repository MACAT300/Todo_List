package com.example.casestudy.mockDatas

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.casestudy.models.TodoEntity

// TodoDao：负责跟 Room database 沟通，例如 add / read / update / delete
@Dao
interface TodoDao {

    // 新增一个 todo 进 database
    @Insert
    suspend fun insertTodo(todo: TodoEntity)

    // 拿 status 是 NEW 的 todo，显示在 New Word
    @Query("SELECT * FROM todos WHERE status = 'NEW'")
    suspend fun getNewTodos(): List<TodoEntity>

    // 拿 status 是 DONE 的 todo，显示在 Completed Word
    @Query("SELECT * FROM todos WHERE status = 'DONE'")
    suspend fun getCompletedTodos(): List<TodoEntity>

    // 根据 id 拿一个 todo，用在 Details 页面
    @Query("SELECT * FROM todos WHERE id = :id")
    suspend fun getTodoById(id: Int): TodoEntity?

    // 根据 id 删除一个 todo
    @Query("DELETE FROM todos WHERE id = :id")
    suspend fun deleteTodoById(id: Int)

    // 更新 todo，例如改 title / details / status
    @Update
    suspend fun updateTodo(todo: TodoEntity)

    // 删除整个 todo object
    @Delete
    suspend fun deleteTodo(todo: TodoEntity)
}