package com.ssafy.smartstoredb.dao

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.ssafy.smartstoredb.db.DBHelper

abstract class AbstractDao(val context:Context) {

    val writableDatabase: SQLiteDatabase
        get() = DBHelper(context).writableDatabase

    val readableDatabase: SQLiteDatabase
        get() = DBHelper(context).readableDatabase

}
