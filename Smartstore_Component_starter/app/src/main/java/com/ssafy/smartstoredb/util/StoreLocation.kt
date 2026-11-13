package com.ssafy.smartstoredb.util

import android.location.Location
import com.google.android.gms.maps.model.LatLng

// 매장 위치 정보 및 거리 계산 (OrderFragment, MapFragment, ShoppingListFragment 공용)
object StoreLocation {
    const val NAME = "SSAFY 매장"
    val LATLNG = LatLng(36.1071, 128.4164) // SSAFY 구미 캠퍼스 부근 (근사값, 필요 시 수정)

    // 현재 위치 → 매장까지 거리(m)
    fun distanceFrom(lat: Double, lng: Double): Float {
        val result = FloatArray(1)
        Location.distanceBetween(lat, lng, LATLNG.latitude, LATLNG.longitude, result)
        return result[0]
    }

    fun format(meter: Float): String =
        if (meter >= 1000) String.format("%.1fkm", meter / 1000) else "${meter.toInt()}m"
}
