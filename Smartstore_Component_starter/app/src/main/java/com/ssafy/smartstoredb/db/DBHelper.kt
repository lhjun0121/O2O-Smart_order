package com.ssafy.smartstoredb.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import androidx.core.database.sqlite.transaction

private const val TAG = "DBHelper_싸피"

class DBHelper(val context: Context)
    : SQLiteOpenHelper(context, "smartstore.db", null, 1) {

    private lateinit var db: SQLiteDatabase
    private var query:String = ""

    // 테이블 생성 쿼리
    override fun onCreate(db: SQLiteDatabase) {
        loadAssets()

        val splitArray =  query.split(";")

        db.transaction {
            splitArray.forEach {
                if (it.length > 1) {
                    Log.d(TAG, "onCreate: ${it}")
                    execSQL(it.trim())
                }
            }
        }
    }

    private fun loadAssets(){
        try{
            BufferedReader(InputStreamReader(context.assets.open("create_table.sql"))).useLines {
                query = it.fold(""){ acc, text ->
                    "$acc\n$text"
                }
            }
            query.trim()
        }catch(e: IOException){
            Log.e(TAG, "onCreate: assets 파일 로딩 실패", e)
        }
    }

    //  upgrade 가 필요한 경우 기존 테이블 drop 후 onCreate로 새롭게 생성
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        val query = """
            drop table t_user;
            drop table t_product;
            drop table t_order;
            drop table t_order_detail;                                                 
            drop table t_stamp ;
            drop table t_comment;
        """.trimIndent()

        val splitArray =  query.split(";")

        splitArray.forEach {
            if(it.trim().length > 1){
                Log.d(TAG, "onCreate: ${it}")
                db.execSQL(it.trim())
            }
        }
        Log.d(TAG, "onOpen: database 삭제 완료")

        onCreate(db)
    }

    override fun onOpen(db: SQLiteDatabase?) {
        super.onOpen(db)
        this.db = db!!
        Log.d(TAG, "onOpen: database 준비 완료")
    }

    override fun close() {
        super.close()
        Log.d(TAG, "onOpen: database close!!!!!")
    }
}
