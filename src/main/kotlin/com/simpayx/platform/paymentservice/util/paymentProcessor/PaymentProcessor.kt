package com.simpayx.platform.paymentservice.util.paymentProcessor

import com.simpayx.platform.paymentservice.model.PaymentRequest
import com.simpayx.platform.paymentservice.model.PaymentResponse
import com.simpayx.platform.paymentservice.util.serviceAdapter.ServiceAdapter
import org.springframework.beans.factory.annotation.Autowired

abstract class PaymentProcessor(val processorName: String) {
    @Autowired
    var serviceAdapters : Map<String,ServiceAdapter> = mutableMapOf()

    abstract fun charge(paymentRequest: PaymentRequest): PaymentResponse
}