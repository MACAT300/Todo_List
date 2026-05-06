package com.example.casestudy.fragments

import android.app.Dialog
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.casestudy.R
import com.example.casestudy.TodoFragment.AddWordFragment
import com.example.casestudy.adapter.TodoAdapter
import com.example.casestudy.mockDatas.TodoDatabase
import com.example.casestudy.models.TodoEntity
import kotlinx.coroutines.launch

// CompletedWordFragment：负责显示已经完成的 words/tasks
class CompletedWordFragment : Fragment(R.layout.completed_todo_fragment) {

    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyStateLayout: LinearLayout

    // 保存 completed list，sort 的时候会用到
    private var completedTodoList: List<TodoEntity> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerView)
        emptyStateLayout = view.findViewById(R.id.emptyStateLayout)

        val addButton: AppCompatButton = view.findViewById(R.id.button)
        val sortButton: ImageButton = view.findViewById(R.id.imageButton3)

        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        // 当 data 有改变时，重新读取 completed list
        parentFragmentManager.setFragmentResultListener(
            "todo_changed_completed",
            viewLifecycleOwner
        ) { _, _ ->
            loadCompletedTodos()
        }

        // 第一次进入页面时读取 completed data
        loadCompletedTodos()

        // 点击 Add button，进入 AddWordFragment
        addButton.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.main, AddWordFragment())
                .addToBackStack(null)
                .commit()
        }

        // 点击 sort button，打开 sort dialog
        sortButton.setOnClickListener {
            showSortDialog()
        }
    }

    // 回到这个页面时重新读取 data
    override fun onResume() {
        super.onResume()

        if (::recyclerView.isInitialized) {
            loadCompletedTodos()
        }
    }

    // 从 Room database 读取 status 是 DONE 的资料
    private fun loadCompletedTodos() {
        val todoDao = TodoDatabase.getDatabase(requireContext()).todoDao()

        lifecycleScope.launch {
            completedTodoList = todoDao.getCompletedTodos()
            showList(completedTodoList)
        }
    }

    // 显示 list，如果没有 data 就显示 empty state
    private fun showList(list: List<TodoEntity>) {
        if (list.isEmpty()) {
            recyclerView.visibility = View.GONE
            emptyStateLayout.visibility = View.VISIBLE
        } else {
            recyclerView.visibility = View.VISIBLE
            emptyStateLayout.visibility = View.GONE

            recyclerView.adapter = TodoAdapter(list) { todo ->
                val fragment = WordDetailsFragment()

                val bundle = Bundle()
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
        }
    }

    // 显示 sort dialog，并根据用户选择排序
    private fun showSortDialog() {
        val dialog = Dialog(requireContext())
        dialog.setContentView(R.layout.dialog_sort)

        val rgSortOrder: RadioGroup = dialog.findViewById(R.id.rgSortOrder)
        val rgSortBy: RadioGroup = dialog.findViewById(R.id.rgSortBy)
        val rbAscending: RadioButton = dialog.findViewById(R.id.rbAscending)
        val rbTitle: RadioButton = dialog.findViewById(R.id.rbTitle)
        val btnDone: Button = dialog.findViewById(R.id.btnDone)

        rbAscending.isChecked = true
        rbTitle.isChecked = true

        btnDone.setOnClickListener {
            val isAscending = rgSortOrder.checkedRadioButtonId == R.id.rbAscending
            val sortByTitle = rgSortBy.checkedRadioButtonId == R.id.rbTitle

            val sortedList = if (sortByTitle) {
                if (isAscending) {
                    completedTodoList.sortedBy { it.title }
                } else {
                    completedTodoList.sortedByDescending { it.title }
                }
            } else {
                if (isAscending) {
                    completedTodoList.sortedBy { it.id }
                } else {
                    completedTodoList.sortedByDescending { it.id }
                }
            }

            showList(sortedList)
            dialog.dismiss()
        }

        dialog.show()
    }
}