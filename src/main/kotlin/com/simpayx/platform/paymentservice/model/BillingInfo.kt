package com.simpayx.platform.paymentservice.model

data class BillingInfo(
        val taxes: List<Taxes>?,
        val charges: List<Charges>?,
        val discounts: List<Discounts>?,
        val taxableAmount: Int,
        val toatalWithCharges: Int,
        val totalWithTax: Int,
        val currency: String,
        val paymentMethod: String,
        val paymentStatus: String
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
