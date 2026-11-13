package com.ssafy.smartstoredb.fragment

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import com.ssafy.smartstoredb.activity.MainActivity
import com.ssafy.smartstoredb.adapter.CommentAdapter
import com.ssafy.smartstoredb.databinding.FragmentMenuDetailBinding
import com.ssafy.smartstoredb.dto.OrderDetail
import com.ssafy.smartstoredb.dto.Product
import com.ssafy.smartstoredb.dao.ProductDao
import com.ssafy.smartstoredb.util.CommonUtils

//메뉴 상세 화면 . Order탭 - 특정 메뉴 선택시 열림
private const val TAG = "MenuDetailFragment_싸피"
class MenuDetailFragment : Fragment(){
    private lateinit var mainActivity: MainActivity
    private lateinit var commentAdapter: CommentAdapter
    private lateinit var product: Product
    private var productId = -1

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mainActivity = context as MainActivity
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mainActivity.hideBottomNav(true)

        arguments?.let {
            productId = it.getInt("productId", -1)
            Log.d(TAG, "onCreate: $productId")
        }
    }

    private var _binding:FragmentMenuDetailBinding? = null
    private val binding
        get() = _binding!!
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMenuDetailBinding.inflate(inflater, container, false)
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
        initListener()
        initCommentAdapter()

    }

    private fun initData(){
        product = ProductDao(requireContext()).getProductWithComments(productId)
    }

    private fun initView(){
        binding.txtMenuName.text = product.name
        binding.txtMenuPrice.text = CommonUtils.makeComma(product.price)

        val img = requireContext().resources.getIdentifier(product.img, "drawable", requireContext().packageName)
        binding.menuImage.setImageResource(img)
    }

    private fun initListener() {
        binding.btnAddCount.setOnClickListener {
            var cnt = binding.textMenuCount.text.toString().toInt()
            binding.textMenuCount.text = (++cnt).toString()
        }

        binding.btnMinusCount.setOnClickListener {
            var cnt = binding.textMenuCount.text.toString().toInt()
            if (cnt == 1) {
                return@setOnClickListener
            }

            binding.textMenuCount.text = (--cnt).toString()
        }

        //담기
        binding.btnAddList.setOnClickListener {
            val orderDetail = OrderDetail(productId, binding.textMenuCount.text.toString().toInt()).also {
                it.img = product.img
                it.unitPrice = product.price
                it.productType = product.type
                it.productName = product.name
            }
            mainActivity.shoppingList.add(orderDetail)
            Toast.makeText(mainActivity, "상품이 장바구니에 담겼습니다.", Toast.LENGTH_SHORT).show()
        }

        // Comment 등록 Event 구현해야 함.
    }

    private fun initCommentAdapter() {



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
            MenuDetailFragment().apply {
                arguments = Bundle().apply {
                    putInt(key, value)
                }
            }
    }
}
