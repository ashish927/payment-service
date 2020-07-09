package com.simpayx.platform.paymentservice.repository

import OrderDetails
import com.google.cloud.firestore.Firestore
import org.springframework.stereotype.Repository


@Repository
class FiresotreRepository(private var db: Firestore) {

    final fun findOrderByIdAndBusinessId(id: String, businessId: String): OrderDetails {
        val ordersCollection = db.collection("orders-data-test")
        val query = ordersCollection
                .select("billingInfo.currency", "billingInfo.totalWithTax")
                .whereEqualTo("id", id)
                .whereEqualTo("businessId", businessId)
        val querySnapshot = query.get()
        val orders: MutableList<OrderDetails> = querySnapshot.get().toObjects(OrderDetails::class.java)
        return orders.first()
    }
}