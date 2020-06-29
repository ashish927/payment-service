package com.simpayx.platform.paymentservice.service

import com.simpayx.platform.paymentservice.model.PaymentRequest
import com.simpayx.platform.paymentservice.model.PaymentResponse

interface Payment {
    fun charge(paymentRequest: PaymentRequest): PaymentResponse
}