package com.ssafy.smartstoredb.adapter

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.ssafy.smartstoredb.R
import com.ssafy.smartstoredb.databinding.ListItemOrderBinding
import com.ssafy.smartstoredb.dto.UserOrderDetail
import com.ssafy.smartstoredb.util.CommonUtils

//주문내역
private const val TAG = "OrderAdapter_싸피"
class MypageOrderListAdapter(val context: Context, val list:List<UserOrderDetail>) :RecyclerView.Adapter<MypageOrderListAdapter.OrderHolder>(){


    inner class OrderHolder(private val binding: ListItemOrderBinding) : RecyclerView.ViewHolder(binding.root){
        fun bindInfo(data:UserOrderDetail){
            val img = context.resources.getIdentifier(data.img, "drawable", context.packageName)
            binding.menuImage.setImageResource(img)
            if(data.sumQuantity > 1){
                binding.textMenuNames.text = "${data.productName} 외 ${data.sumQuantity -1}건"  //외 x건
            }else{
                binding.textMenuNames.text = data.productName
            }
            binding.textMenuPrice.text = CommonUtils.makeComma(data.sumPrice)
            binding.textMenuDate.text = CommonUtils.dateformatter(data.orderDate)
            binding.textCompleted.text = "픽업완료" // or 준비중
            //클릭연결
            itemView.setOnClickListener{
                Log.d(TAG, "bindInfo: ${data.orderId}")
                itemClickListner.onClick(it, layoutPosition, data.orderId)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderHolder {
        val binding = ListItemOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OrderHolder(binding)
    }

    override fun onBindViewHolder(holder: OrderHolder, position: Int) {
        holder.bindInfo(list[position])
    }

    override fun getItemCount(): Int {
        return list.size
    }

    //클릭 인터페이스 정의 사용하는 곳에서 만들어준다.
    interface ItemClickListener {
        fun onClick(view: View,  position: Int, orderid:Int)
    }
    //클릭리스너 선언
    private lateinit var itemClickListner: ItemClickListener
    //클릭리스너 등록 매소드
    fun setItemClickListener(itemClickListener: ItemClickListener) {
        this.itemClickListner = itemClickListener
    }
}

