package com.simpayx.platform.paymentservice.model

data class OrderDetails(
        val id: String,
        val businessId: String,
        val merchantId: String,
        val resourceId: String?,
        val info: Info?,
        val items: List<Items>?,
        val billingInfo: BillingInfo,
        val feedback: Feedback?
)

data class Info(
        val server: String,
        val startedAt: String?,
        val completedAt: String?,
        val lastUpdatedAt: String?,
        val status: String,
        val feedbackGiven: Boolean?,
        val needAssistance: Boolean?,
        val activeParticipants: List<OrderedBy>?,
        val type: OrderType?
)

data class Items(
        val id: String,
        val catalogueId: String,
        val name: String,
        val cataloguePrice: Int,
        val addedAt: String?,
        val quantity: Int,
        val offerPrice: Int,
        val state: String,
        val additionalRequest: String?,
        val description: String,
        val orderedBy: OrderedBy,
        val rejectReason: String,
        val customizations: List<Customizations>

)

data class OrderedBy(
        val journeyLocation: String?,
        val sessionId: String?,
        val participantName: JourneyLocation?
)

data class Feedback(
        val rating: String,
        val comment: String,
        val entityId : String,
        val entityType: String
)

//data class TimeStamp(
//        val seconds: Long?,
//        val nanoseconds: Long?
//)

data class BillingInfo(
        val taxes: List<Taxes>?,
        val charges: List<Charges>?,
        val discounts: List<Discounts>?,
        val taxableAmount: Int?,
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

data class Options(
    val name : String,
    val price : String
)

data class Customizations (
    val name: String,
    val options: List<Options>,
    val choiceLimit: Int,
    val description: String,
    val isAddOn: Boolean,
    val displaySequence: Int,
    val isActive: Boolean,
    val isEnabled: Boolean
)

enum class OrderType(type: String) {
    GROUP("group"),
    INDIVIDUAL("individual")
}


enum class JourneyLocation(location: String) {
    DINERS_JOURNEY("diners"),
    ORDER_JOURNEY("order")
}