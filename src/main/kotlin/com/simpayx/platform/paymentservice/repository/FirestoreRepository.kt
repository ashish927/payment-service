package com.simpayx.platform.paymentservice.repository

import OrderDetails
import com.fasterxml.jackson.databind.ObjectMapper
import com.google.cloud.firestore.Firestore
import org.springframework.stereotype.Repository
import java.util.*


@Repository
class FirestoreRepository(private val db: Firestore,
                          private val objectMapper: ObjectMapper) {

    final fun findOrderById(id: String): OrderDetails {
        val orderData = db.collection("orders-data-test").document(id)
        return Optional.ofNullable(orderData.get())
                .map { it.get() }
                .map { objectMapper.convertValue(it.data, OrderDetails::class.java) }
                .get()
    }
}