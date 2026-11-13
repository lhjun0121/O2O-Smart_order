package com.ssafy.smartstoredb.util

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.ssafy.smartstoredb.ApplicationClass
import com.ssafy.smartstoredb.dto.User

class SharedPreferencesUtil (context: Context) {
    val SHARED_PREFERENCES_NAME = "smartstore_preference"

    var preferences: SharedPreferences =
        context.getSharedPreferences(SHARED_PREFERENCES_NAME, Context.MODE_PRIVATE)

    //사용자 정보 저장
    fun putUser(user:User){
        val editor = preferences.edit()
        editor.putString("id", user.id)
        editor.putString("name", user.name)
        editor.apply()
    }

    fun getUser(): User{
        val id = preferences.getString("id", "")
        if (id != ""){
            val name = preferences.getString("name", "")
            return User(id!!, name!!, "",0)
        }else{
            return User()
        }
    }

    fun deleteUser(){
        //preference 지우기 (수정)
        val editor = preferences.edit()
        editor.remove("id").remove("name")
        editor.apply()
    }

    @Synchronized
    fun removeNotice(content: String) {
        val notices = getNotice()
        if (notices.remove(content)) setNotice(notices)
    }

    @Synchronized
    fun addNotice(info: String) {
        val list = getNotice()

        list.add(0, info)
        val json = Gson().toJson(list)

        preferences.edit().let {
            it.putString("notice", json)
            it.apply()
        }
    }

    fun setNotice(list: MutableList<String>) {
        preferences.edit().let {
            it.putString("notice", Gson().toJson(list))
            it.apply()
        }
    }

    fun getNotice() : MutableList<String> {
        val str = preferences.getString("notice", "")!!
        val list = if(str.isEmpty()) mutableListOf<String>() else Gson().fromJson(str, MutableList::class.java) as MutableList<String>

        return list
    }
}
