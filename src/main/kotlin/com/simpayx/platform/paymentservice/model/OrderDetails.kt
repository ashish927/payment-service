package com.simpayx.platform.paymentservice.model

import java.time.ZonedDateTime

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
        val startedAt: TimeStamp?,
        val completedAt: TimeStamp?,
        val lastUpdatedAt: TimeStamp?,
        val status: String,
        val feedbackGiven: Boolean?,
        val needAssistance: Boolean?,
        val activeParticipants: List<OrderedBy>?
)

data class Items(
        val id: String,
        val catalogueId: String,
        val name: String,
        val cataloguePrice: Int,
        val addedAt: TimeStamp?,
        val quantity: Int,
        val offerPrice: Int,
        val state: String,
        val additionalRequest: String?,
        val description: String,
        val orderedBy: OrderedBy
)

data class OrderedBy(
        val journeyLocation: String?,
        val sessionId: String?,
        val participantName: String?
)

data class Feedback(
        val rating: String,
        val comment: String
)

data class TimeStamp(
        val seconds: Long?,
        val nanoseconds: Long?
)
