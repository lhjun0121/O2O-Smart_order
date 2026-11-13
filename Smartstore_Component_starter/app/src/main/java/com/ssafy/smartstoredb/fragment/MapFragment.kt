package com.ssafy.smartstoredb.fragment

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.MarkerOptions
import com.ssafy.smartstoredb.R
import com.ssafy.smartstoredb.activity.MainActivity
import com.ssafy.smartstoredb.databinding.FragmentMapBinding
import com.ssafy.smartstoredb.util.PermissionChecker
import com.ssafy.smartstoredb.util.StoreLocation

// Order 탭 - 지도 화면 (F916 회원 위치 알림)
class MapFragment : Fragment(), OnMapReadyCallback {
    private lateinit var mainActivity: MainActivity
    private var _binding: FragmentMapBinding? = null
    private val binding get() = _binding!!

    private var googleMap: GoogleMap? = null

    // registerForActivityResult는 onCreate 이전에 등록해야 하므로 필드로 생성
    private val permissionChecker = PermissionChecker(this)
    private val permissions = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mainActivity = requireActivity() as MainActivity
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        map.uiSettings.isZoomControlsEnabled = true

        // 매장 마커 + 매장 중심으로 확대
        map.addMarker(MarkerOptions().position(StoreLocation.LATLNG).title(StoreLocation.NAME))
            ?.tag = "store"
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(StoreLocation.LATLNG, 15f))

        // 매장 마커 클릭 시 매장 상세 dialog
        map.setOnMarkerClickListener { marker ->
            if (marker.tag == "store") {
                showDialogStore()
                true
            } else false
        }

        checkLocationPermission()
    }

    private fun checkLocationPermission() {
        if (permissionChecker.checkPermission(requireContext(), permissions)) {
            enableMyLocation()
        } else {
            permissionChecker.setOnGrantedListener { enableMyLocation() }
            permissionChecker.requestPermissionLauncher.launch(permissions)
        }
    }

    // 내 위치를 파란 점으로 표시 + 우측 상단 내 위치 버튼
    @SuppressLint("MissingPermission")
    private fun enableMyLocation() {
        googleMap?.apply {
            isMyLocationEnabled = true
            uiSettings.isMyLocationButtonEnabled = true
        }
    }

    private fun showDialogStore() {
        AlertDialog.Builder(requireContext()).apply {
            setView(R.layout.dialog_map_store)
            setTitle("매장 상세")
            setCancelable(true)
            setPositiveButton("전화걸기") { dialog, _ -> dialog.cancel() } // F918에서 구현
            setNegativeButton("길찾기") { dialog, _ -> dialog.cancel() }   // F918에서 구현
        }.create().show()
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
