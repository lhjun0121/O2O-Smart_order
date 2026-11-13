package com.ssafy.smartstoredb.dao

import android.content.ContentValues
import android.content.Context
import com.ssafy.smartstoredb.dto.Comment

private const val TAG = "CommentService_싸피"
class CommentDao(context: Context) : AbstractDao(context) {
    companion object{
        val TABLE = "t_comment"
        val COLUMNS = arrayOf("id", "user_id", "product_id", "rating", "comment")
    }

    // comment 목록 조회.
    fun getCommentList(productId: Int): List<Comment> {
        val list = arrayListOf<Comment>()
        readableDatabase.use { db ->
            db.query(
                TABLE,
                COLUMNS,
                "product_id=?",
                arrayOf(productId.toString()),
                null,
                null,
                "${COLUMNS[0]} desc"
            ).use {
                if (it.moveToFirst()) {
                    do {
                        val comment = Comment(
                            it.getInt(0),
                            it.getString(1),
                            it.getInt(2),
                            it.getFloat(3),
                            it.getString(4)
                        )
                        list.add(comment)
                    } while (it.moveToNext())
                }
            }
        }
        return list
    }

    // comment 쓰기
    fun createComment(comment: Comment): Long {
        val contentValues = ContentValues().apply {
            put(COLUMNS[1], comment.userId)
            put(COLUMNS[2], comment.productId)
            put(COLUMNS[3], comment.rating)
            put(COLUMNS[4], comment.comment)
        }

        val result:Long
        writableDatabase.use{ db ->
            db.beginTransaction()
            result = db.insert(TABLE, null, contentValues)
            if (result > 0) {
                db.setTransactionSuccessful()
            }
            db.endTransaction()

        }
        return result
    }

    fun updateComment(comment: Comment, inputText: String): Int {
        val contentValues = ContentValues().apply {
            put(COLUMNS[1], comment.userId)
            put(COLUMNS[2], comment.productId)
            put(COLUMNS[3], comment.rating)
            put(COLUMNS[4], inputText)
        }

        val result:Int
        writableDatabase.use{ db ->
            db.beginTransaction()
            result = db.update(TABLE, contentValues ,"id=?", arrayOf(comment.id.toString()))
            if (result > 0) {
                db.setTransactionSuccessful()
            }
            db.endTransaction()
        }

        return result
    }

    fun deleteComment(id: Int): Int {
        val result:Int

        writableDatabase.use{db ->
            db.beginTransaction()
            result = db.delete(TABLE, "id=?", arrayOf(id.toString()))
            if (result > 0) {
                db.setTransactionSuccessful()
            }
            db.endTransaction()

        }
        return result
    }

}
