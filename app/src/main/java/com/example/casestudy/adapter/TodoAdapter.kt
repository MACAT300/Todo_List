package com.example.casestudy.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.casestudy.R
import com.example.casestudy.models.TodoEntity

// Adapter：负责把 TodoEntity list 显示在 RecyclerView
class TodoAdapter(
    private val todoList: List<TodoEntity>,
    private val onItemClick: (TodoEntity) -> Unit
) : RecyclerView.Adapter<TodoAdapter.TodoViewHolder>() {

    // ViewHolder：负责连接 todo_item.xml 里面的 TextView
    inner class TodoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val titleTextView: TextView = itemView.findViewById(R.id.textViewTitle)
        val detailsTextView: TextView = itemView.findViewById(R.id.textViewDetails)
    }

    // 创建 item layout，把 todo_item.xml 变成 View
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TodoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.todo_item, parent, false)
        return TodoViewHolder(view)
    }

    // 把每一个 todo 的资料放进 item 里面显示
    override fun onBindViewHolder(holder: TodoViewHolder, position: Int) {
        val todo = todoList[position]

        holder.titleTextView.text = todo.title
        holder.detailsTextView.text = todo.details

        holder.itemView.setOnClickListener {
            onItemClick(todo)
        }
    }

    // 告诉 RecyclerView list 有几个 item
    override fun getItemCount(): Int {
        return todoList.size
    }
}