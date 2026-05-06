package com.example.casestudy.fragments

import android.app.Dialog
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.casestudy.R
import com.example.casestudy.TodoFragment.AddWordFragment
import com.example.casestudy.mockDatas.TodoDatabase
import com.example.casestudy.models.ToDoStatus
import com.example.casestudy.models.TodoEntity
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

// WordDetailsFragment：负责显示一个 word 的 details，也处理 Done / Update / Delete
class WordDetailsFragment : Fragment(R.layout.word_details_fragment) {

    // 保存当前 todo 的 id，用来从 Room 找回这个 item
    private var todoId: Int = -1

    // 保存当前正在显示的 todo，Done / Update 时会用到
    private var currentTodo: TodoEntity? = null

    private lateinit var tvTitle: TextView
    private lateinit var tvMeaning: TextView
    private lateinit var tvSynonym: TextView
    private lateinit var tvDetails: TextView

    private lateinit var doneButton: MaterialButton
    private lateinit var updateButton: MaterialButton
    private lateinit var deleteButton: MaterialButton

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        todoId = arguments?.getInt("id", -1) ?: -1

        tvTitle = view.findViewById(R.id.tvTitle)
        tvMeaning = view.findViewById(R.id.tvMeaning)
        tvSynonym = view.findViewById(R.id.tvSynonym)
        tvDetails = view.findViewById(R.id.tvDetails)

        val backButton: ImageButton = view.findViewById(R.id.backButton)
        doneButton = view.findViewById(R.id.btnDone)
        updateButton = view.findViewById(R.id.btnUpdate)
        deleteButton = view.findViewById(R.id.btnDelete)

        // 当 todo 被 update 后，Details 页面重新读取最新资料
        parentFragmentManager.setFragmentResultListener(
            "todo_changed_details",
            viewLifecycleOwner
        ) { _, _ ->
            loadTodoDetails()
        }

        // 第一次进入 Details 时读取资料
        loadTodoDetails()

        // 返回上一页前，通知 list 重新读取资料
        backButton.setOnClickListener {
            sendRefreshToLists()
            parentFragmentManager.popBackStack()
        }

        // 点击 Done，先弹出 confirm completed dialog
        doneButton.setOnClickListener {
            showConfirmCompleteDialog()
        }

        // 点击 Update，进入 AddWordFragment 的 update mode
        updateButton.setOnClickListener {
            openUpdatePage()
        }

        // 点击 Delete，先弹出 confirm delete dialog
        deleteButton.setOnClickListener {
            showConfirmDeleteDialog()
        }
    }

    // 回到 Details 时重新读取最新资料
    override fun onResume() {
        super.onResume()

        if (todoId != -1 && ::tvTitle.isInitialized) {
            loadTodoDetails()
        }
    }

    // 根据 todoId 从 Room database 读取最新 details
    private fun loadTodoDetails() {
        if (todoId == -1) {
            Toast.makeText(requireContext(), "Item not found", Toast.LENGTH_SHORT).show()
            return
        }

        val todoDao = TodoDatabase.getDatabase(requireContext()).todoDao()

        lifecycleScope.launch {
            val todo = todoDao.getTodoById(todoId)

            if (todo == null) {
                sendRefreshToLists()
                parentFragmentManager.popBackStack()
                return@launch
            }

            currentTodo = todo

            tvTitle.text = todo.title
            tvMeaning.text = todo.meaning ?: ""
            tvSynonym.text = todo.synonyms ?: ""
            tvDetails.text = todo.details

            // 如果已经 completed，就隐藏 Done button
            if (todo.status == ToDoStatus.DONE) {
                doneButton.visibility = View.GONE
            } else {
                doneButton.visibility = View.VISIBLE
            }
        }
    }

    // 显示确认完成 dialog
    private fun showConfirmCompleteDialog() {
        val dialog = Dialog(requireContext())
        dialog.setContentView(R.layout.confirm_completed)

        val yesButton: MaterialButton = dialog.findViewById(R.id.btnCompleted)
        val noButton: MaterialButton = dialog.findViewById(R.id.btnNo)

        yesButton.setOnClickListener {
            markTodoAsDone()
            dialog.dismiss()
        }

        noButton.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    // 把当前 todo 的 status 改成 DONE
    private fun markTodoAsDone() {
        val todo = currentTodo

        if (todo == null) {
            Toast.makeText(requireContext(), "Cannot update this item", Toast.LENGTH_SHORT).show()
            return
        }

        val updatedTodo = todo.copy(
            status = ToDoStatus.DONE
        )

        val todoDao = TodoDatabase.getDatabase(requireContext()).todoDao()

        lifecycleScope.launch {
            todoDao.updateTodo(updatedTodo)

            Toast.makeText(
                requireContext(),
                "Moved to completed",
                Toast.LENGTH_SHORT
            ).show()

            sendRefreshToAll()
            parentFragmentManager.popBackStack()
        }
    }

    // 打开 AddWordFragment，并传入旧资料，让它变成 Update Word
    private fun openUpdatePage() {
        val todo = currentTodo

        if (todo == null) {
            Toast.makeText(requireContext(), "Cannot update this item", Toast.LENGTH_SHORT).show()
            return
        }

        val fragment = AddWordFragment()

        val bundle = Bundle()
        bundle.putBoolean("isUpdate", true)
        bundle.putInt("id", todo.id)
        bundle.putString("title", todo.title)
        bundle.putString("meaning", todo.meaning)
        bundle.putString("synonyms", todo.synonyms)
        bundle.putString("details", todo.details)
        bundle.putString("status", todo.status.name)

        fragment.arguments = bundle

        parentFragmentManager.beginTransaction()
            .replace(R.id.main, fragment)
            .addToBackStack(null)
            .commit()
    }

    // 显示确认删除 dialog
    private fun showConfirmDeleteDialog() {
        val dialog = Dialog(requireContext())
        dialog.setContentView(R.layout.confirm_delete)

        val cancelButton: MaterialButton = dialog.findViewById(R.id.btnCancel)
        val confirmDeleteButton: MaterialButton = dialog.findViewById(R.id.btnDelete)

        cancelButton.setOnClickListener {
            dialog.dismiss()
        }

        confirmDeleteButton.setOnClickListener {
            deleteTodo()
            dialog.dismiss()
        }

        dialog.show()
    }

    // 从 Room database 删除当前 todo
    private fun deleteTodo() {
        if (todoId == -1) {
            Toast.makeText(requireContext(), "Cannot delete this item", Toast.LENGTH_SHORT).show()
            return
        }

        val todoDao = TodoDatabase.getDatabase(requireContext()).todoDao()

        lifecycleScope.launch {
            todoDao.deleteTodoById(todoId)

            Toast.makeText(
                requireContext(),
                "Deleted successfully",
                Toast.LENGTH_SHORT
            ).show()

            sendRefreshToAll()
            parentFragmentManager.popBackStack()
        }
    }

    // 通知 New 和 Completed list refresh
    private fun sendRefreshToLists() {
        parentFragmentManager.setFragmentResult("todo_changed_new", Bundle())
        parentFragmentManager.setFragmentResult("todo_changed_completed", Bundle())
    }

    // 通知 Details、New、Completed 全部 refresh
    private fun sendRefreshToAll() {
        parentFragmentManager.setFragmentResult("todo_changed_details", Bundle())
        parentFragmentManager.setFragmentResult("todo_changed_new", Bundle())
        parentFragmentManager.setFragmentResult("todo_changed_completed", Bundle())
    }
}