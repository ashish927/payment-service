package com.simpayx.platform.paymentservice.service

import OrderDetails
import com.simpayx.platform.paymentservice.model.PaymentRequest
import com.simpayx.platform.paymentservice.model.PaymentResponse
import com.simpayx.platform.paymentservice.model.PaymentStatus
import com.simpayx.platform.paymentservice.repository.FirestoreRepository
import com.stripe.Stripe
import com.stripe.exception.CardException
import com.stripe.model.PaymentIntent
import com.stripe.param.PaymentIntentCreateParams
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.util.*

@Component
class StripePaymentService(
        @Value("\${stripe.api.key}") private val apiKey: String,
        private val firestoreRepository: FirestoreRepository
) : Payment {

    init {
        Stripe.apiKey = apiKey
    }

    override fun charge(paymentRequest: PaymentRequest): PaymentResponse {
        return try {
            Optional.ofNullable(paymentRequest.paymentIntentId)
                    .map { generateResponse(updatePaymentIntent(paymentRequest)) }
                    .orElseGet { generateResponse(createPaymentIntent(paymentRequest)) }
        } catch (err: CardException) {
            val paymentIntentId = err.stripeError.paymentIntent.id
            val paymentIntent = PaymentIntent.retrieve(paymentIntentId)
            generateResponse(paymentIntent)
        }
    }

    private fun createPaymentIntent(paymentRequest: PaymentRequest): PaymentIntent {
        val orderDetails: OrderDetails = firestoreRepository.findOrderById(paymentRequest.orderId)
        val params = PaymentIntentCreateParams.builder()
                .setCurrency(orderDetails.billingInfo.currency)
                .setAmount(orderDetails.billingInfo.totalWithTax.toLong())
                .setPaymentMethod(paymentRequest.paymentMethodId)
                .setConfirm(true)
                .setConfirmationMethod(PaymentIntentCreateParams.ConfirmationMethod.MANUAL)
                .setErrorOnRequiresAction(false)
                .putMetadata("orderId", orderDetails.id)
                .putMetadata("businessId", orderDetails.businessId)
                .build()
        return PaymentIntent.create(params)
    }

    private fun updatePaymentIntent(paymentRequest: PaymentRequest): PaymentIntent {
        val intent: PaymentIntent = PaymentIntent.retrieve(paymentRequest.paymentIntentId)
        return intent.confirm()
    }

    private fun generateResponse(intent: PaymentIntent): PaymentResponse {
        val paymentResponse = PaymentResponse(intent)
        when (intent.status) {
            "requires_action", "requires_source_action" -> {
                paymentResponse.actionRequired = true
                paymentResponse.status = PaymentStatus.INCOMPLETE
                paymentResponse.message = "Authentication required"
            }
            "requires_payment_method", "requires_source" -> {
                paymentResponse.status = PaymentStatus.FAILED
                paymentResponse.message = "Your card was denied, please provide a new payment method";
            }
            "succeeded" -> {
                paymentResponse.status = PaymentStatus.SUCCESS
                paymentResponse.message = "Payment complete"
            }
            else -> paymentResponse.message = "Unrecognized status"
        }
        return paymentResponse
    }
}