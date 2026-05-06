package com.example.casestudy.TodoFragment

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.casestudy.R
import com.example.casestudy.mockDatas.TodoDatabase
import com.example.casestudy.models.ToDoStatus
import com.example.casestudy.models.TodoEntity
import kotlinx.coroutines.launch

// AddWordFragment：负责 Add 新 word，也负责 Update 旧 word
class AddWordFragment : Fragment(R.layout.add_word_fragment) {

    // 用来判断现在是 Add mode 还是 Update mode
    private var isUpdate: Boolean = false

    // Update 时会用到原本 todo 的 id
    private var todoId: Int = 0

    // 保留原本的 status，例如 NEW 或 DONE
    private var todoStatus: ToDoStatus = ToDoStatus.NEW

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val backButton: ImageButton = view.findViewById(R.id.backButton)

        val tvHeader: TextView = view.findViewById(R.id.tvHeader)
        val etTitle: EditText = view.findViewById(R.id.etTitle)
        val etMeaning: EditText = view.findViewById(R.id.etMeaning)
        val etSynonyms: EditText = view.findViewById(R.id.etSynonyms)
        val etDetails: EditText = view.findViewById(R.id.etDetails)
        val addButton: Button = view.findViewById(R.id.AddBtnSubmit)

        // 取得 Room database 的 DAO，用来 insert 或 update
        val todoDao = TodoDatabase.getDatabase(requireContext()).todoDao()

        // 检查是不是从 Details 页面进来做 update
        isUpdate = arguments?.getBoolean("isUpdate", false) ?: false

        // 如果是 Update mode，就把旧资料显示在 input 里面
        if (isUpdate) {
            todoId = arguments?.getInt("id", 0) ?: 0

            val title = arguments?.getString("title") ?: ""
            val meaning = arguments?.getString("meaning") ?: ""
            val synonyms = arguments?.getString("synonyms") ?: ""
            val details = arguments?.getString("details") ?: ""
            val statusString = arguments?.getString("status") ?: ToDoStatus.NEW.name

            todoStatus = ToDoStatus.valueOf(statusString)

            tvHeader.text = "Update Word"
            addButton.text = "Update"

            etTitle.setText(title)
            etMeaning.setText(meaning)
            etSynonyms.setText(synonyms)
            etDetails.setText(details)
        } else {
            tvHeader.text = "Add New Word"
            addButton.text = "Add"
        }

        // 返回上一页
        backButton.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // 点击 Add / Update button 后，读取 input 的资料
        addButton.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val meaning = etMeaning.text.toString().trim()
            val synonyms = etSynonyms.text.toString().trim()
            val details = etDetails.text.toString().trim()

            if (title.isEmpty()) {
                etTitle.error = "Title is required"
                return@setOnClickListener
            }

            if (details.isEmpty()) {
                etDetails.error = "Details is required"
                return@setOnClickListener
            }

            // Update mode：更新旧资料
            if (isUpdate) {
                val updatedTodo = TodoEntity(
                    id = todoId,
                    title = title,
                    meaning = meaning,
                    synonyms = synonyms,
                    details = details,
                    status = todoStatus
                )

                lifecycleScope.launch {
                    todoDao.updateTodo(updatedTodo)

                    Toast.makeText(
                        requireContext(),
                        "Updated successfully",
                        Toast.LENGTH_SHORT
                    ).show()

                    sendRefreshToAll()
                    parentFragmentManager.popBackStack()
                }

                // Add mode：新增资料
            } else {
                val newTodo = TodoEntity(
                    title = title,
                    meaning = meaning,
                    synonyms = synonyms,
                    details = details,
                    status = ToDoStatus.NEW
                )

                lifecycleScope.launch {
                    todoDao.insertTodo(newTodo)

                    Toast.makeText(
                        requireContext(),
                        "Added successfully",
                        Toast.LENGTH_SHORT
                    ).show()

                    sendRefreshToLists()
                    parentFragmentManager.popBackStack()
                }
            }
        }
    }

    // 通知 New 和 Completed list 重新读取 database
    private fun sendRefreshToLists() {
        parentFragmentManager.setFragmentResult("todo_changed_new", Bundle())
        parentFragmentManager.setFragmentResult("todo_changed_completed", Bundle())
    }

    // 通知 Details、New、Completed 全部重新读取 database
    private fun sendRefreshToAll() {
        parentFragmentManager.setFragmentResult("todo_changed_details", Bundle())
        parentFragmentManager.setFragmentResult("todo_changed_new", Bundle())
        parentFragmentManager.setFragmentResult("todo_changed_completed", Bundle())
    }
}