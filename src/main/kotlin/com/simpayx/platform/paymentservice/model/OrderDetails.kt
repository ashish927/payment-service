package com.simpayx.platform.paymentservice.model

data class OrderDetails(
        val id: String,
        val businessId: String,
        val merchantId: String,
        val resourceId: String?,
        val billingInfo: BillingInfo
)

class BillingInfo{
    var taxes: List<Taxes>? = null
    var charges: List<Charges>? = null
    var discounts: List<Discounts>?= null
    var taxableAmount: Int = 0
    var totalWithCharges: Int?= null
    var totalWithTax: Int?= null
    var tipAmount: Int?= null
    var totalTax: Int?= null
    var totalDiscount: Int?= null
    var currency: String = ""
    var paymentMethod: String = ""
    var paymentStatus: String?= null
    var transactionId: String?= null
    var finalTotal: Int = 0
}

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
