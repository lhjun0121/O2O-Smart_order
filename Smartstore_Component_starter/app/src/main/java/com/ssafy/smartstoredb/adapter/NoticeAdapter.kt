package com.ssafy.smartstoredb.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ssafy.smartstoredb.ApplicationClass
import com.ssafy.smartstoredb.databinding.ListItemNoticeBinding

class NoticeAdapter : RecyclerView.Adapter<NoticeAdapter.NoticeHolder>() {
    private val store get() = ApplicationClass.sharedPreferencesUtil
    private var notices = store.getNotice()

    class NoticeHolder(val binding: ListItemNoticeBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = NoticeHolder(
        ListItemNoticeBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: NoticeHolder, position: Int) {
        val content = notices[position]
        holder.binding.textNoticeContent.text = content
        holder.binding.deleteNotice.setOnClickListener { store.removeNotice(content) }
    }

    override fun getItemCount() = notices.size

    fun refresh() {
        notices = store.getNotice()
        notifyDataSetChanged()
    }
}
