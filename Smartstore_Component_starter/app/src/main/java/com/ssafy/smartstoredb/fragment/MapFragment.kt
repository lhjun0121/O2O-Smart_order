package com.ssafy.smartstoredb.fragment

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.Fragment
import com.ssafy.smartstoredb.R
import com.ssafy.smartstoredb.activity.MainActivity

// Order 탭 - 지도 화면
class MapFragment : Fragment(){
    private lateinit var mainActivity: MainActivity
    private lateinit var map : ImageView

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mainActivity = requireActivity() as MainActivity
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView( inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle? ): View? {
        val view = inflater.inflate(R.layout.fragment_map, container, false)
        map = view.findViewById(R.id.map)
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        map.setOnClickListener {
            showDialogStore()
        }
    }

    override fun onDestroy() {
        mainActivity.hideBottomNav(false)
        super.onDestroy()
    }

    private fun showDialogStore() {
        val builder: AlertDialog.Builder = AlertDialog.Builder(requireContext())
        builder.apply {
            setView(R.layout.dialog_map_store)
            setTitle("매장 상세")
            setCancelable(true)
            setPositiveButton("전화걸기") { dialog, _ ->
                dialog.cancel()
            }
            setNegativeButton("길찾기") { dialog, _ ->
                dialog.cancel()
            }
        }
        builder.create().show()
    }
}
