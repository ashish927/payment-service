package com.simpayx.platform.paymentservice.model

data class OrderDetails(
        val id: String,
        val businessId: String,
        val merchantId: String,
        val resourceId: String?,
        val info: Info?,
        val items: List<Items>?,
        val billingInfo: BillingInfo
)

data class Info(
        val server: String,
        val startedAt: String,
        val completedAt: String,
        val status: String
)

data class Items(
        val catalogueId: String,
        val name: String,
        val cataloguePrice: Int,
        val addedAt: String,
        val quantity: Int,
        val offerPrice: Int,
        val state: String,
        val additionalRequest: String
)

