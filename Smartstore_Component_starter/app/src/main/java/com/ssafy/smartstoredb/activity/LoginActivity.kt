package com.ssafy.smartstoredb.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.ssafy.smartstoredb.ApplicationClass.Companion.sharedPreferencesUtil
import com.ssafy.smartstoredb.R
import com.ssafy.smartstoredb.fragment.JoinFragment
import com.ssafy.smartstoredb.fragment.LoginFragment

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime()) // soft keyboard영역.
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right,
                maxOf(imeInsets.bottom, systemBars.bottom)) // maxOf :둘중 큰값
            insets
        }

        // FCM delivers custom data through the launcher intent on a background notification tap.
        if (savedInstanceState == null && intent.hasExtra("google.message_id")) {
            val content = listOfNotNull(intent.getStringExtra("title"), intent.getStringExtra("body"))
                .filter { it.isNotBlank() }.joinToString("\n")
            if (content.isNotEmpty()) sharedPreferencesUtil.addNotice(content)
        }

        //로그인 된 상태인지 확인
        val user = sharedPreferencesUtil.getUser()

        //로그인 상태 확인. id가 있다면 로그인 된 상태
        if (user.id != ""){
            openFragment(1)
        } else if (savedInstanceState == null) {
            // 가장 첫 화면은 Login 화면 Fragment로 지정
            supportFragmentManager.beginTransaction()
                .replace(R.id.frame_layout_login, LoginFragment())
                .commit()
        }
    }

    fun openFragment(int: Int){
        val transaction = supportFragmentManager.beginTransaction()
        when(int){
            // 1번은 뒤로 가기 누르면 로그인 화면으로 오지 않도록
            // 2번은 뒤로 가기 누르면 로그인 화면으로 오도록.
            1 -> {
                val intent = Intent(this, MainActivity::class.java).apply{
                    addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                startActivity(intent)
            }
            // fragment에서 뒤로가기를 대응하려면, addToBackStack을 활용한다.
            2 -> transaction.replace(R.id.frame_layout_login, JoinFragment())
                .addToBackStack(null)

            3 -> {
                // 회원가입한 뒤 돌아오면, 2번에서 addToBackStack해 놓은게 남아 있어서,
                // stack을 날려 줘야 한다. stack날리기.
                supportFragmentManager.popBackStack()
                transaction.replace(R.id.frame_layout_login, LoginFragment())
            }
        }
        transaction.commit()
    }

}
