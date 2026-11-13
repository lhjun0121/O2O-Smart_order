package com.ssafy.smartstoredb.fragment

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ssafy.smartstoredb.ApplicationClass
import com.ssafy.smartstoredb.activity.MainActivity
import com.ssafy.smartstoredb.adapter.LatestOrderAdapter
import com.ssafy.smartstoredb.adapter.NoticeAdapter
import com.ssafy.smartstoredb.databinding.FragmentHomeBinding

// Home 탭
class HomeFragment : Fragment(){
    private var latestOrderAdapter : LatestOrderAdapter = LatestOrderAdapter()
    private var noticeAdapter: NoticeAdapter = NoticeAdapter()
    private lateinit var mainActivity: MainActivity

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mainActivity = context as MainActivity
    }

    private var _binding:FragmentHomeBinding? = null
    private val binding
        get() = _binding!!
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initUserName()
        initAdapter()
    }

    fun initAdapter() {
        noticeAdapter = NoticeAdapter()
        binding.recyclerViewNoticeOrder.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
            adapter = noticeAdapter
        }

        latestOrderAdapter = LatestOrderAdapter()
        //메인화면에서 최근 목록 클릭시 장바구니로 이동
        latestOrderAdapter.setItemClickListener(object : LatestOrderAdapter.ItemClickListener{
            override fun onClick(view: View, position: Int) {
                //이번 component 에서는 구현하지 않음. 이후 단계 구현.
//                mainActivity.openFragment(1)
            }
        })
        binding.recyclerViewLatestOrder.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = latestOrderAdapter
        }
    }

    private fun initUserName(){
        val user = ApplicationClass.sharedPreferencesUtil.getUser()
        binding.textUserName.text = user.name
    }

    private val noticeListener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key == "notice") noticeAdapter.refresh()
    }

    override fun onStart() {
        super.onStart()
        ApplicationClass.sharedPreferencesUtil.preferences.registerOnSharedPreferenceChangeListener(noticeListener)
        noticeAdapter.refresh()
    }

    override fun onStop() {
        ApplicationClass.sharedPreferencesUtil.preferences.unregisterOnSharedPreferenceChangeListener(noticeListener)
        super.onStop()
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
