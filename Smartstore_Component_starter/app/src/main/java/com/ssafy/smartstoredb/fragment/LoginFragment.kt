package com.ssafy.smartstoredb.fragment

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.ssafy.smartstoredb.ApplicationClass
import com.ssafy.smartstoredb.activity.LoginActivity
import com.ssafy.smartstoredb.databinding.FragmentLoginBinding
import com.ssafy.smartstoredb.dao.UserDao
import kotlin.toString

// 로그인 화면
private const val TAG = "LoginFragment_싸피"
class LoginFragment : Fragment(){
    private lateinit var loginActivity: LoginActivity

    override fun onAttach(context: Context) {
        super.onAttach(context)
        loginActivity = context as LoginActivity
    }

    private var _binding :FragmentLoginBinding? = null
    private val binding
        get() = _binding!!
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 로그인
        binding.btnLogin.setOnClickListener {
            val user = UserDao(loginActivity).login(
                binding.editTextLoginID.text.toString().trim(),
                binding.editTextLoginPW.text.toString()
            )

            if(user.id != ""){
                //로그인 성공
                ApplicationClass.sharedPreferencesUtil.putUser(user)
                loginActivity.openFragment(1)
            }else{
                //로그인 실패
                Toast.makeText(requireActivity(), "id 혹은 pass를 확인", Toast.LENGTH_SHORT).show()
            }
        }








        binding.btnJoin.setOnClickListener { loginActivity.openFragment(2) }



    }



    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
