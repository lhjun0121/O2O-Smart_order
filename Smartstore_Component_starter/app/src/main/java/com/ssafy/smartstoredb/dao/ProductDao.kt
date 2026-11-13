package com.ssafy.smartstoredb.dao

import android.content.Context
import com.ssafy.smartstoredb.dto.Comment
import com.ssafy.smartstoredb.dto.Product

private const val TAG = "UserService_싸피"
class ProductDao(context: Context) : AbstractDao(context) {
    companion object {
        val TABLE = "t_product"
        val COLUMNS = arrayOf("id", "name", "type", "price", "img")

        val COMMENT_TABLE = "t_comment"
        val COMMENT_COLUMNS = arrayOf("id", "user_id", "product_id", "rating", "comment")
    }

    // order 탭
    fun getProductList() : List<Product> {
        val product = arrayListOf<Product>()

        readableDatabase.use { db ->
            db.query(TABLE, COLUMNS, null, null, null, null, null).use {
                if(it.moveToFirst()) {
                    do {
                        product.add( Product(it.getInt(0), it.getString(1), it.getString(2), it.getInt(3), it.getString(4).split(".")[0]))
                    }while(it.moveToNext())
                }
            }
        }

        return product
    }

    //  상품의 단품의 상품정보 조회
    fun getProduct(productId:Int) : Product{
        var product = Product()

        readableDatabase.use { db ->
            db.query(TABLE, COLUMNS, "id=?", arrayOf(productId.toString()), null, null, null).use {
                if(it.moveToNext()){
                    product = Product(it.getInt(0), it.getString(1), it.getString(2), it.getInt(3), it.getString(4).split(".")[0])
                }
            }
        }

        return product
    }

    // Order탭에서 단건 선택. 상품의 Comment 와 함께 조회
    fun getProductWithComments(productId:Int) : Product{
        var product = Product()
        readableDatabase.use { db ->
            db.query(TABLE, COLUMNS, "id=?", arrayOf(productId.toString()), null, null, null).use {
                if(it.moveToNext()){
                    product = Product(it.getInt(0), it.getString(1), it.getString(2), it.getInt(3), it.getString(4).split(".")[0])
                }
            }
        }
        readableDatabase.use { db ->
            db.query(COMMENT_TABLE, COMMENT_COLUMNS, "product_id=?", arrayOf(productId.toString()), null, null, "${CommentDao.COLUMNS[0]} DESC").use {
                if(it.moveToFirst()) {
                    do {
                        product.comment.add(Comment(it.getInt(0),
                            it.getString(1),
                            it.getInt(2),
                            it.getFloat(3),
                            it.getString(4)))
                    }while(it.moveToNext())
                }
            }
        }

        return product
    }
}
