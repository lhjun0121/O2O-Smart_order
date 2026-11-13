package com.ssafy.smartstoredb.fragment

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.ssafy.smartstoredb.ApplicationClass
import com.ssafy.smartstoredb.activity.MainActivity
import com.ssafy.smartstoredb.adapter.MypageOrderListAdapter
import com.ssafy.smartstoredb.databinding.FragmentMypageBinding
import com.ssafy.smartstoredb.dto.UserOrderDetail
import com.ssafy.smartstoredb.dao.UserDao
import java.util.Calendar
import java.util.TimeZone

// MyPage 탭
class MypageFragment : Fragment(){
    private lateinit var orderAdapter : MypageOrderListAdapter
    private lateinit var mainActivity: MainActivity
    private lateinit var list : ArrayList<UserOrderDetail>

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mainActivity = context as MainActivity
    }

    private var _binding:FragmentMypageBinding? = null
    private val binding
        get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMypageBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val id = getUserData()
        initData(id)
        initAdapterAndEvent()
    }

    private fun initData(id:String){
        val curCalendar = Calendar.getInstance(TimeZone.getTimeZone ("UTC"))
        val now = curCalendar.timeInMillis // 현재시간
        curCalendar.add(Calendar.MONTH, -6)
        val before6Mon = curCalendar.timeInMillis // 6개월 전 timemillis

        //주문내역 조회
        list = UserDao(mainActivity).getOrderList(id, now, before6Mon )

        //등급조회

    }

    private fun initAdapterAndEvent() {
        orderAdapter = MypageOrderListAdapter(mainActivity, list)
        orderAdapter.setItemClickListener(object : MypageOrderListAdapter.ItemClickListener{
            override fun onClick(view: View, position: Int, orderid:Int) {
                mainActivity.openFragment(2, "orderId", orderid)
            }
        })

        binding.recyclerViewOrder.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = orderAdapter
        }

        // 로그아웃.
        binding.logout.setOnClickListener {
            mainActivity.openFragment(5)
        }


    }


    //추가
    private fun getUserData():String{
        val user = UserDao(mainActivity).getUser(ApplicationClass.sharedPreferencesUtil.getUser().id)
        binding.textUserId.text = user.id
        val stamps = user.stamps.coerceAtLeast(0)
        val (start, step, grade) = when {
            stamps < 50 -> Triple(0, 10, "씨앗")
            stamps < 125 -> Triple(50, 15, "꽃")
            stamps < 225 -> Triple(125, 20, "열매")
            stamps < 350 -> Triple(225, 25, "커피콩")
            else -> Triple(350, 1, "나무")
        }
        val icon = when (start) {
            0 -> com.ssafy.smartstoredb.R.drawable.seeds
            50 -> com.ssafy.smartstoredb.R.drawable.flower
            125 -> com.ssafy.smartstoredb.R.drawable.coffee_fruit
            225 -> com.ssafy.smartstoredb.R.drawable.coffee_beans
            else -> com.ssafy.smartstoredb.R.drawable.coffee_tree
        }
        binding.imageLevel.setImageResource(icon)
        val progress = (stamps - start) % step
        binding.textUserLevel.text = if (start == 350) grade else "$grade ${(stamps - start) / step + 1}단계"
        binding.proBarUserLevel.max = step
        binding.proBarUserLevel.progress = if (start == 350) step else progress
        binding.textUserNextLevel.text = if (start == 350) "최고 등급" else "$progress/$step"
        binding.textLevelRest.text = "보유 스탬프 ${stamps}개"
        binding.textUserName.text = user.name

        return user.id
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
