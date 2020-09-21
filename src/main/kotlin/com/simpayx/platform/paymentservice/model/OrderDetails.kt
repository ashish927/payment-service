package com.simpayx.platform.paymentservice.model

data class OrderDetails(
        val id: String,
        val businessId: String,
        val merchantId: String,
        val resourceId: String?,
        val billingInfo: BillingInfo
)

data class BillingInfo(
        val taxes: List<Taxes>?,
        val charges: List<Charges>?,
        val discounts: List<Discounts>?,
        val taxableAmount: Double,
        val totalWithCharges: Double?,
        val totalWithTax: Double?,
        val tipAmount: Double?,
        val totalTax: Double?,
        val totalDiscount: Double?,
        val currency: String,
        val paymentMethod: String,
        val paymentStatus: String?,
        val transactionId: String?,
        val finalTotal: Double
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
