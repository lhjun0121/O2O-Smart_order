package com.ssafy.smartstoredb.adapter

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ssafy.smartstoredb.databinding.ListItemShoppingListBinding
import com.ssafy.smartstoredb.dto.OrderDetail

private const val TAG = "ShoppingListAdapter_싸피"
class ShoppingListAdapter(private val context: Context,
                          private val items: MutableList<OrderDetail>,
                          private val listener: ItemRemoveListener):RecyclerView.Adapter<ShoppingListAdapter.ShoppingListHolder>(){

    inner class ShoppingListHolder(private val binding: ListItemShoppingListBinding) : RecyclerView.ViewHolder(binding.root){

        fun bindInfo(){
            val item = items[layoutPosition]

            val imgId = context.resources.getIdentifier(item.img, "drawable", context.packageName)
            binding.menuImage.setImageResource(imgId)

            Log.d(TAG, "bindInfo: ${item}")
            binding.textShoppingMenuName.text = item.productName
            binding.textShoppingMenuCount.text = "${item.quantity} 잔"
            binding.textShoppingMenuMoney.text = "${item.unitPrice} 원"
            binding.textShoppingMenuMoneyAll.text = "${item.quantity.times(item.unitPrice)} 원"

            binding.imageShoppingRemove.setOnClickListener {
                items.removeAt(layoutPosition)
                listener.onItemRemove(item, layoutPosition)
                notifyItemRemoved(layoutPosition)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ShoppingListHolder {
        return  ShoppingListHolder(ListItemShoppingListBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: ShoppingListHolder, position: Int) {
        holder.bindInfo()
    }

    override fun getItemCount(): Int {
        return items.size
    }

    interface ItemRemoveListener {
        fun onItemRemove(item: OrderDetail, position: Int)
    }
}

