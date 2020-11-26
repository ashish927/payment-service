package com.simpayx.platform.paymentservice.model

data class OrderDetails(
        val id: String,
        val businessId: String,
        val merchantId: String,
        val resourceId: String?,
        val billingInfo: BillingInfo,
        val type:String
)

data class BillingInfo(
        val taxes: List<Taxes>?,
        val charges: List<Charges>?,
        val discounts: List<Discounts>?,
        val taxableAmount: Int,
        val totalWithCharges: Int?,
        val totalWithTax: Int?,
        val tipAmount: Int?,
        val totalTax: Int?,
        val totalDiscount: Int?,
        val currency: String,
        val paymentMethod: String,
        val paymentStatus: String?,
        val transactionId: String?,
        val finalTotal: Int
)

data class Discounts(
        val description: String,
        val value: Int
)

data class Taxes(
        val type: String,
        val value: Int
)

data class Charges(
        val type: String,
        val value: Int
)
