package com.ssafy.smartstoredb.fragment

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.ssafy.smartstoredb.ApplicationClass
import com.ssafy.smartstoredb.R
import com.ssafy.smartstoredb.activity.MainActivity
import com.ssafy.smartstoredb.adapter.ShoppingListAdapter
import com.ssafy.smartstoredb.databinding.FragmentShoppingListBinding
import com.ssafy.smartstoredb.dto.Order
import com.ssafy.smartstoredb.dao.OrderDao
import com.ssafy.smartstoredb.dto.OrderDetail
import com.ssafy.smartstoredb.util.PermissionChecker
import com.ssafy.smartstoredb.util.StoreLocation

private const val TAKEOUT_LIMIT_METER = 200f

// 장바구니.
class ShoppingListFragment : Fragment(){
    private lateinit var shoppingListAdapter : ShoppingListAdapter
    private lateinit var mainActivity: MainActivity

    private var isInShop : Boolean = true

    private var _binding: FragmentShoppingListBinding? = null
    private val binding get() = _binding!!

    private var productSum = 0
    private var productCnt = 0

    // F906: Take-out 주문 시 매장과의 거리 확인용 위치 권한
    private val permissionChecker = PermissionChecker(this)
    private val permissions = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )


    override fun onAttach(context: Context) {
        super.onAttach(context)
        mainActivity = context as MainActivity
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mainActivity.hideBottomNav(true)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentShoppingListBinding.inflate(inflater, container, false)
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

        mainActivity.shoppingList.forEach {
            productCnt += it.quantity
            productSum += it.unitPrice.times(it.quantity)
        }

        binding.textShoppingCount.text = "총 ${productCnt}개"
        binding.textShoppingMoney.text = "$productSum 원"


        initButton()
        initRecyclerView()
    }

    private fun initButton() {
        binding.btnShop.setOnClickListener {
            binding.btnShop.background = ContextCompat.getDrawable(requireContext(), R.drawable.button_color)
            binding.btnTakeout.background = ContextCompat.getDrawable(requireContext(), R.drawable.button_non_color)
            isInShop = true
        }
        binding.btnTakeout.setOnClickListener {
            binding.btnTakeout.background = ContextCompat.getDrawable(requireContext(), R.drawable.button_color)
            binding.btnShop.background = ContextCompat.getDrawable(requireContext(), R.drawable.button_non_color)
            isInShop = false
        }
        binding.btnOrder.setOnClickListener {
            if (mainActivity.shoppingList.isEmpty()) {
                Toast.makeText(mainActivity, "장바구니가 비어 있습니다.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if(isInShop) showDialogForOrderInShop()
            else checkLocationPermission()
        }
    }

    // Take-out: 위치 권한 확인 후 매장과의 거리 판정
    private fun checkLocationPermission() {
        if (permissionChecker.checkPermission(requireContext(), permissions)) {
            orderTakeout()
        } else {
            permissionChecker.setOnGrantedListener { orderTakeout() }
            permissionChecker.requestPermissionLauncher.launch(permissions)
        }
    }

    // 매장과 200m 이상이면 확인 dialog, 200m 미만이면 바로 주문
    @SuppressLint("MissingPermission")
    private fun orderTakeout() {
        LocationServices.getFusedLocationProviderClient(requireContext())
            .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location ->
                if (_binding == null) return@addOnSuccessListener

                // 위치를 받지 못하면 거리를 알 수 없으므로 확인 dialog로 처리
                if (location == null) {
                    showDialogForOrderTakeoutOver200m()
                    return@addOnSuccessListener
                }

                val distance = StoreLocation.distanceFrom(location.latitude, location.longitude)
                if (distance >= TAKEOUT_LIMIT_METER) showDialogForOrderTakeoutOver200m()
                else completedOrder()
            }
            .addOnFailureListener {
                if (_binding != null) showDialogForOrderTakeoutOver200m()
            }
    }

    private fun initRecyclerView() {

        shoppingListAdapter = ShoppingListAdapter(mainActivity,
            mainActivity.shoppingList,
            object : ShoppingListAdapter.ItemRemoveListener {
                override fun onItemRemove(item: OrderDetail, position: Int) {
                    productCnt -= item.quantity
                    productSum -= item.unitPrice * item.quantity

                    binding.textShoppingCount.text = "총 ${productCnt}개"
                    binding.textShoppingMoney.text = "$productSum 원"
                }
            })

        binding.recyclerViewShoppingList.apply {
            val linearLayoutManager = LinearLayoutManager(requireContext())
            linearLayoutManager.orientation = LinearLayoutManager.VERTICAL
            layoutManager = linearLayoutManager
            adapter = shoppingListAdapter
        }

    }

    private fun showDialogForOrderInShop() {
        val builder: AlertDialog.Builder = AlertDialog.Builder(requireContext())
        builder.setTitle("알림")
        builder.setMessage("Table NFC를 찍어주세요.\n")
        builder.setCancelable(true)
        builder.setNegativeButton("취소") { dialog, _ ->
            dialog.cancel()
        }
        builder.create().show()
    }
    private fun showDialogForOrderTakeoutOver200m() {
        val builder: AlertDialog.Builder = AlertDialog.Builder(requireContext())
        builder.setTitle("알림")
        builder.setMessage(
            "현재 고객님의 위치가 매장과 200m 이상 떨어져 있습니다.\n정말 주문하시겠습니까?"
        )
        builder.setCancelable(true)
        builder.setPositiveButton("확인") { _, _ ->
            completedOrder()
        }
        builder.setNegativeButton("취소") { dialog, _ ->
            dialog.cancel()
        }
        builder.create().show()
    }

    private fun completedOrder(){
        val order = Order(
            id = -1,
            userId = ApplicationClass.sharedPreferencesUtil.getUser().id,
            orderTable = "앱 주문",
            orderTime = -1L,
            completed = "N"
        )
        order.details = mainActivity.shoppingList

        OrderDao(mainActivity).makeOrder(order)
        mainActivity.shoppingList.clear()
        mainActivity.onBackPressed()

        Toast.makeText(mainActivity,"주문이 완료되었습니다.",Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    override fun onDestroy() {
        mainActivity.hideBottomNav(false)
        super.onDestroy()
    }


}
