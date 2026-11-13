package com.ssafy.smartstoredb.fragment

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.ssafy.smartstoredb.activity.MainActivity
import com.ssafy.smartstoredb.adapter.MypageOrderDetailListAdapter
import com.ssafy.smartstoredb.databinding.FragmentOrderDetailBinding
import com.ssafy.smartstoredb.dto.Order
import com.ssafy.smartstoredb.dao.OrderDao
import com.ssafy.smartstoredb.util.CommonUtils

// 주문상세화면, My탭  - 주문내역 선택시 팝업
private const val TAG = "OrderDetailFragment_싸피"
class MypageOrderDetailFragment : Fragment(){
    private lateinit var orderDetailListAdapter: MypageOrderDetailListAdapter
    private lateinit var mainActivity: MainActivity

    private var orderId = -1
    private lateinit var orderWithDetails:Order

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mainActivity = context as MainActivity
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mainActivity.hideBottomNav(true)

        arguments?.let {
            orderId = it.getInt("orderId")
        }

    }

    private var _binding:FragmentOrderDetailBinding? = null
    private val binding
        get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOrderDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    private fun applySystemBarInsets(rootView: View) {
        ViewCompat.setOnApplyWindowInsetsListener(rootView) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            // xml에 padding이 들어가 있는 경우는 그대로 적용하도록
            view.updatePadding(
                left = view.paddingLeft,
                top = view.paddingTop ,
                right = view.paddingRight,
                bottom = systemBars.bottom
            )
            insets
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // 시스템 inset 처리
        applySystemBarInsets(binding.root)

        initData()
        initView()
        initAdapter()
    }

    private fun initData(){
        orderWithDetails = OrderDao(mainActivity).getOrderWithDetails(orderId)
    }

    private fun initView(){
        binding.tvOrderDate.text = CommonUtils.dateformatter(orderWithDetails.orderTime)
        binding.tvTotalPrice.text = CommonUtils.makeComma(orderWithDetails.totalPrice)
    }

    private fun initAdapter(){
        orderDetailListAdapter = MypageOrderDetailListAdapter(mainActivity, orderWithDetails.details)
        binding.recyclerViewOrderDetailList.apply {
            val linearLayoutManager = LinearLayoutManager(context)
            linearLayoutManager.orientation = LinearLayoutManager.VERTICAL
            layoutManager = linearLayoutManager
            adapter = orderDetailListAdapter
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    override fun onDestroy() {
        mainActivity.hideBottomNav(false)
        super.onDestroy()
    }

    companion object {
        @JvmStatic
        fun newInstance(key:String, value:Int) =
            MypageOrderDetailFragment().apply {
                arguments = Bundle().apply {
                    putInt(key, value)
                }
            }
    }
}
