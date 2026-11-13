package com.ssafy.smartstoredb.dao

import android.content.ContentValues
import android.content.Context
import android.util.Log
import com.ssafy.smartstoredb.dto.*

private const val TAG = "OrderService_싸피"
class OrderDao(context: Context) : AbstractDao(context) {
    companion object {
        val TABLE = "t_order"
        val COLUMNS = arrayOf("o_id", "user_id", "order_table", "order_time", "completed")

        val DETAIL_TABLE = "t_order_detail"
        val DETAIL_COLUMNS = arrayOf("d_id", "order_id", "product_id", "quantity")

        val STAMP_TABLE = "t_stamp"
        val STAMP_COLUMNS = arrayOf("id", "user_id", "order_id", "quantity")
    }

    // MyPage. 주문 상세.
    fun getOrderWithDetails(orderId:Int) : Order {
        var order = Order()
        readableDatabase.use { db ->
            db.query(TABLE, COLUMNS, "o_id=?", arrayOf(orderId.toString()), null, null, null).use {
                if(it.moveToNext()){
                    order = Order(it.getInt(0),
                        it.getString(1),
                        it.getString(2),
                        it.getLong(3),
                        it.getString(4))
                }
            }
        }
        readableDatabase.use { db ->
            db.query(DETAIL_TABLE, DETAIL_COLUMNS, "order_id=?", arrayOf(orderId.toString()), null, null, null).use {
                if(it.moveToFirst()) {
                    do {
                        val quantity = it.getInt(3)
                        val productId = it.getInt(2)
                        val detail = OrderDetail(it.getInt(0),
                            it.getInt(1),
                            productId,
                            quantity)

                        //단가, 이미지, 상품명 추가
                        val product = ProductDao(context).getProduct(productId)
                        detail.unitPrice = product.price
                        detail.img = product.img
                        detail.productName = product.name
                        detail.productType = product.type

                        //토탈합계 계산
                        order.totalPrice += quantity * product.price
                        order.totalQnanty += quantity
                        //  대표상품 세팅
                        if( order.topProductName == "") order.topProductName = detail.productName
                        if( order.topImg == "") order.topImg = detail.img


                        order.details.add( detail )

                    }while(it.moveToNext())
                }
            }
        }

        return order
    }


    fun makeOrder(order: Order) {
        writableDatabase.use { db ->
            val contentValues = ContentValues().also {
                it.put(COLUMNS[1], order.userId)
                it.put(COLUMNS[2], order.orderTable)
                it.put(COLUMNS[4], "N")
            }

            db.beginTransaction()

            runCatching {

                // 1. order table insert
                val orderId = db.insert(TABLE, null, contentValues)
                val list = order.details
                var totalAmount = 0
                list.forEach {
                    val contentValues = ContentValues().also { values ->
                        values.put(DETAIL_COLUMNS[1], orderId)
                        values.put(DETAIL_COLUMNS[2], it.productId)
                        values.put(DETAIL_COLUMNS[3], it.quantity)
                    }
                    // 2. order_detail table insert
                    db.insert(DETAIL_TABLE, null, contentValues)

                    contentValues.clear()

                    contentValues.also { values ->
                        values.put(STAMP_COLUMNS[1], order.userId)
                        values.put(STAMP_COLUMNS[2], orderId)
                        values.put(STAMP_COLUMNS[3], it.quantity)
                    }

                    // 3. stamp table insert
                    db.insert(STAMP_TABLE, null, contentValues)

                    totalAmount += it.quantity
                }
                // 현재 stamp 조회
                val amount = db.query(UserDao.TABLE, arrayOf(UserDao.COLUMNS[3]), "id=?", arrayOf(order.userId), null, null, null).use {
                    it.moveToLast()
                    it.getInt(0)
                }

                contentValues.clear()
                contentValues.also { values ->
                    values.put(UserDao.COLUMNS[3], amount + totalAmount)
                }
                // 4. user table update
                db.update(UserDao.TABLE, contentValues, "id=?", arrayOf(order.userId))

                db.setTransactionSuccessful()
            }.onFailure {
                Log.d(TAG, "makeOrder: 주문 실패, $it")                
            }.also { //finally

                db.endTransaction()

            }
        }
    }


}
