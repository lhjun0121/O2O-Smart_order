package com.ssafy.smartstoredb.fragment

import android.os.Bundle
import android.content.res.ColorStateList
import android.graphics.Color
import android.view.View
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import com.ssafy.smartstoredb.R
import com.ssafy.smartstoredb.dao.UserDao
import com.ssafy.smartstoredb.databinding.FragmentJoinBinding

class JoinFragment : Fragment(R.layout.fragment_join) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentJoinBinding.bind(view)
        val dao = UserDao(requireContext())
        var checkedId: String? = null
        val normalTint = binding.btnConfirm.backgroundTintList
        binding.editTextJoinID.doAfterTextChanged {
            checkedId = null
            binding.btnConfirm.backgroundTintList = normalTint
        }
        binding.btnConfirm.setOnClickListener {
            binding.btnConfirm.backgroundTintList = normalTint
            val id = binding.editTextJoinID.text.toString().trim()
            checkedId = null
            when {
                id.isEmpty() -> binding.editTextJoinID.error = "아이디를 입력하세요."
                !dao.isAvailableId(id) -> binding.editTextJoinID.error = "이미 사용 중인 아이디입니다."
                else -> {
                    checkedId = id
                    Toast.makeText(requireContext(), "사용 가능한 아이디입니다.", Toast.LENGTH_SHORT).show()
                }
            }
        }
        binding.btnJoin.setOnClickListener {
            val id = binding.editTextJoinID.text.toString().trim()
            val name = binding.editTextJoinName.text.toString().trim()
            val password = binding.editTextJoinPW.text.toString()
            when {
                id.isEmpty() -> binding.editTextJoinID.error = "아이디를 입력하세요."
                id != checkedId -> {
                    binding.btnConfirm.backgroundTintList = ColorStateList.valueOf(Color.RED)
                    Toast.makeText(requireContext(), "ID를 체크해 주세요.", Toast.LENGTH_SHORT).show()
                }
                name.isEmpty() -> binding.editTextJoinName.error = "이름을 입력하세요."
                password.isBlank() -> binding.editTextJoinPW.error = "비밀번호를 입력하세요."
                dao.join(id, name, password) == -1L -> {
                    checkedId = null
                    binding.editTextJoinID.error = "가입하지 못했습니다. 아이디를 다시 확인하세요."
                }
                else -> {
                    Toast.makeText(requireContext(), "가입이 완료되었습니다.", Toast.LENGTH_SHORT).show()
                    parentFragmentManager.popBackStack()
                }
            }
        }
    }
}
