package com.example.casestudy.ViewPagerAdapters

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.casestudy.TodoFragment.NewTodoFragment
import com.example.casestudy.fragments.CompletedWordFragment


class NewTodoViewPageAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> NewTodoFragment()
            1 -> CompletedWordFragment()
            else -> NewTodoFragment()
        }
    }
}