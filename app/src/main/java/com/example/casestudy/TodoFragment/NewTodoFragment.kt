package com.example.casestudy.TodoFragment

import android.app.Dialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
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
import com.example.casestudy.adapter.TodoAdapter
import com.example.casestudy.fragments.WordDetailsFragment
import com.example.casestudy.mockDatas.TodoDatabase
import com.example.casestudy.models.TodoEntity
import kotlinx.coroutines.launch

// NewTodoFragment：负责显示 status 是 NEW 的 words/tasks
class NewTodoFragment : Fragment(R.layout.new_todo_fragment) {

    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyStateLayout: LinearLayout

    // 保存 New Word list，search 和 sort 会用到
    private var newTodoList: List<TodoEntity> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerView)
        emptyStateLayout = view.findViewById(R.id.emptyStateLayout)

        val addButton: AppCompatButton = view.findViewById(R.id.button)
        val sortButton: ImageButton = view.findViewById(R.id.imageButton3)
        val searchEditText: EditText = view.findViewById(R.id.editTextText2)

        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        // 当 data 有改变时，重新读取 New Word list
        parentFragmentManager.setFragmentResultListener(
            "todo_changed_new",
            viewLifecycleOwner
        ) { _, _ ->
            loadNewTodos()
        }

        // 第一次进入页面时读取 NEW data
        loadNewTodos()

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

        // Search function：根据输入的 keyword 过滤 list
        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val keyword = s.toString().trim()

                val filteredList = newTodoList.filter { todo ->
                    todo.title.contains(keyword, ignoreCase = true) ||
                            todo.details.contains(keyword, ignoreCase = true) ||
                            (todo.meaning?.contains(keyword, ignoreCase = true) == true) ||
                            (todo.synonyms?.contains(keyword, ignoreCase = true) == true)
                }

                showList(filteredList)
            }

            override fun afterTextChanged(s: Editable?) {
            }
        })
    }

    // 回到这个页面时重新读取 data
    override fun onResume() {
        super.onResume()

        if (::recyclerView.isInitialized) {
            loadNewTodos()
        }
    }

    // 从 Room database 读取 status 是 NEW 的资料
    private fun loadNewTodos() {
        val todoDao = TodoDatabase.getDatabase(requireContext()).todoDao()

        lifecycleScope.launch {
            newTodoList = todoDao.getNewTodos()
            showList(newTodoList)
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
                    newTodoList.sortedBy { it.title }
                } else {
                    newTodoList.sortedByDescending { it.title }
                }
            } else {
                if (isAscending) {
                    newTodoList.sortedBy { it.id }
                } else {
                    newTodoList.sortedByDescending { it.id }
                }
            }

            showList(sortedList)
            dialog.dismiss()
        }

        dialog.show()
    }
}