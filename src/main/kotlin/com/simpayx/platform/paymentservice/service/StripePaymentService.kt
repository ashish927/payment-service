package com.simpayx.platform.paymentservice.service

import OrderDetails
import com.simpayx.platform.paymentservice.model.PaymentRequest
import com.simpayx.platform.paymentservice.model.PaymentResponse
import com.simpayx.platform.paymentservice.model.PaymentStatus
import com.simpayx.platform.paymentservice.repository.FiresotreRepository
import com.stripe.Stripe
import com.stripe.exception.CardException
import com.stripe.model.PaymentIntent
import com.stripe.param.PaymentIntentCreateParams
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component

@Component
class StripePaymentService(
        @Value("\${stripe.api.key}")
        val apiKey: String,
        val firesotreRepository: FiresotreRepository
) : Payment {

    init {
        Stripe.apiKey = apiKey
    }

    override fun charge(paymentRequest: PaymentRequest): PaymentResponse {
        try {
            return if (paymentRequest.paymentIntentId == null)
                generateResponse(createPaymentIntent(paymentRequest))
            else
                generateResponse(updatePaymentIntent(paymentRequest))
        } catch (err: CardException) {
            val paymentIntentId = err.stripeError.paymentIntent.id
            val paymentIntent = PaymentIntent.retrieve(paymentIntentId)
            return generateResponse(paymentIntent)
        }
    }

    private fun createPaymentIntent(paymentRequest: PaymentRequest): PaymentIntent {
        val orderDetails: OrderDetails = firesotreRepository.findOrderByIdAndBusinessId(paymentRequest.invoice.businessId,
                paymentRequest.invoice.orderId)
        val params = PaymentIntentCreateParams.builder()
                .setCurrency(orderDetails.billingInfo?.currency)
                .setAmount(orderDetails.billingInfo?.totalWithTax?.toLong())
                .setPaymentMethod(paymentRequest.paymentMethodId)
                .setConfirm(true)
                .setConfirmationMethod(PaymentIntentCreateParams.ConfirmationMethod.MANUAL)
                .setErrorOnRequiresAction(false)
                .putMetadata("orderId", paymentRequest.invoice.orderId)
                .putMetadata("businessId", paymentRequest.invoice.businessId)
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