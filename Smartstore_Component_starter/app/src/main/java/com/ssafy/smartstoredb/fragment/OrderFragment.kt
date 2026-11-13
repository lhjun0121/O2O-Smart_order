package com.ssafy.smartstoredb.fragment

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.ssafy.smartstoredb.activity.MainActivity
import com.ssafy.smartstoredb.adapter.MenuAdapter
import com.ssafy.smartstoredb.databinding.FragmentOrderBinding
import com.ssafy.smartstoredb.dto.Product
import com.ssafy.smartstoredb.dao.ProductDao
import com.ssafy.smartstoredb.util.PermissionChecker
import com.ssafy.smartstoredb.util.StoreLocation

// 하단 주문 탭
private const val TAG = "OrderFragment_싸피"
class OrderFragment : Fragment(){
    private lateinit var menuAdapter: MenuAdapter
    private lateinit var mainActivity: MainActivity
    private lateinit var prodList:List<Product>

    // F916: 위치 권한 (registerForActivityResult는 onCreate 이전에 등록해야 하므로 필드로 생성)
    private val permissionChecker = PermissionChecker(this)
    private val permissions = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mainActivity = context as MainActivity
    }

    private var _binding:FragmentOrderBinding? = null
    private val binding
        get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOrderBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initData()
        initAdapter()

        binding.recyclerViewMenu.apply {
            layoutManager = GridLayoutManager(context,3)

            adapter = menuAdapter
        }

        binding.floatingBtn.setOnClickListener{
            //장바구니 이동
            mainActivity.openFragment(1)
        }

        binding.btnMap.setOnClickListener{
            mainActivity.openFragment(4)
        }

        checkLocationPermission()
    }

    private fun initData(){
        prodList = ProductDao(requireContext()).getProductList()
//        Log.d(TAG, "initData: prodList: ${prodList}")
    }

    private fun initAdapter(){
        menuAdapter = MenuAdapter(requireContext(), prodList)
        menuAdapter.setItemClickListener(object : MenuAdapter.ItemClickListener{
            override fun onClick(view: View, position: Int, productId:Int) {
                mainActivity.openFragment(3, "productId", productId)
            }
        })
    }

    // F916: 위치 권한 확인 후 매장과의 거리 표시
    private fun checkLocationPermission() {
        if (permissionChecker.checkPermission(requireContext(), permissions)) {
            showDistance()
        } else {
            permissionChecker.setOnGrantedListener { showDistance() }
            permissionChecker.requestPermissionLauncher.launch(permissions)
        }
    }

    @SuppressLint("MissingPermission")
    private fun showDistance() {
        LocationServices.getFusedLocationProviderClient(requireContext())
            .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location ->
                if (location == null || _binding == null) return@addOnSuccessListener

                val distance = StoreLocation.distanceFrom(location.latitude, location.longitude)
                binding.textDistance.text = "매장과의 거리가 ${StoreLocation.format(distance)} 입니다."
            }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

}
