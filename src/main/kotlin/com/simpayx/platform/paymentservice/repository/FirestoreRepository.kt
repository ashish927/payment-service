package com.simpayx.platform.paymentservice.repository

import OrderDetails
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.registerKotlinModule
import com.google.api.core.ApiFuture
import com.google.cloud.firestore.DocumentSnapshot
import com.google.cloud.firestore.Firestore
import org.springframework.stereotype.Repository


@Repository
class FirestoreRepository(private var db: Firestore) {

    final fun findOrderById(id: String): OrderDetails {
        val orderData = db.collection("orders-data-test")
                .document(id)
        val DocumentSnapshot: ApiFuture<DocumentSnapshot> = orderData.get()
        val document = DocumentSnapshot.get()
        val order = ObjectMapper().registerKotlinModule()
                .convertValue(document.data, OrderDetails::class.java)
       return order
    }
}