package com.simpayx.platform.paymentservice.model

import com.stripe.model.PaymentIntent

data class PaymentRequest(
        val paymentMethodId: String?,
        val paymentIntentId: String?,
        val customerId: String?,
        val invoice: Invoice
)
data class Invoice(
        val businessId: String,
        val orderId: String
)
class PaymentResponse {
    val txnId: String
    val paymentIntentId: String
    val charges: String
    val paymentMethod: String
    val clientSecret: String
    var status: PaymentStatus = PaymentStatus.NONE
    var actionRequired: Boolean = false
    var message: String = "No message"

    constructor(paymentIntent: PaymentIntent){
        txnId = if (paymentIntent.charges.data.size > 0)
            paymentIntent.charges.data[0].balanceTransaction else "no txn"
         charges = if (paymentIntent.charges.data.size > 0)
            paymentIntent.charges.data[0].amount.toString() else "no amount"
        paymentIntentId = paymentIntent.id
        paymentMethod = paymentIntent.paymentMethod
        clientSecret = paymentIntent.clientSecret
    }
}

enum class PaymentStatus {
    SUCCESS, FAILED, INCOMPLETE, NONE
}