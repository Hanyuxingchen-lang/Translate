package com.example.translate.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.translate.databinding.ItemCultureBinding
import com.example.translate.model.CultureBean

class CultureAdapter : ListAdapter<CultureBean, CultureAdapter.ViewHolder>(DiffCallback()) {
    private var selectedPosition = -1

    inner class ViewHolder(private val binding: ItemCultureBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(bean: CultureBean) {
            binding.tvKey.text = bean.key
            binding.tvChina.text = bean.china
            binding.tvEngland.text = bean.england
            binding.tvAmerica.text = bean.america
            binding.tvRussia.text = bean.russia
            binding.tvFrance.text = bean.france

            // 选中状态
            itemView.isSelected = adapterPosition == selectedPosition
            itemView.setOnClickListener {
                selectedPosition = adapterPosition
                notifyDataSetChanged()
            }
        }

        fun getCurrentBean(): CultureBean = getItem(adapterPosition)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCultureBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    fun getSelectedBean(): CultureBean? {
        // 新增：检查selectedPosition是否有效
        return if (selectedPosition != -1 && selectedPosition < itemCount) {
            getItem(selectedPosition)
        } else {
            null
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<CultureBean>() {
        override fun areItemsTheSame(oldItem: CultureBean, newItem: CultureBean): Boolean {
            return oldItem.key == newItem.key
        }

        override fun areContentsTheSame(oldItem: CultureBean, newItem: CultureBean): Boolean {
            return oldItem == newItem
        }
    }
}