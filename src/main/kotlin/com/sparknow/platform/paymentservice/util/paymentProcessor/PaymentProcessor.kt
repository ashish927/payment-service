package com.simpayx.platform.paymentservice.util.paymentProcessor

import com.simpayx.platform.paymentservice.model.PaymentRecord
import com.simpayx.platform.paymentservice.model.PaymentRequest
import com.simpayx.platform.paymentservice.model.PaymentResponse
import com.simpayx.platform.paymentservice.util.serviceAdapter.ServiceAdapter
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.mongodb.repository.MongoRepository

interface PaymentRecordRepository: MongoRepository<PaymentRecord, String>


abstract class PaymentProcessor(
        val processorName: String,
        val serviceAdapters : Map<String,ServiceAdapter>
) {

    abstract fun charge(paymentRequest: PaymentRequest): PaymentResponse
}