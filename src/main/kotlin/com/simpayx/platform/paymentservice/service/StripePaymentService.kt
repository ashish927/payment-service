package com.simpayx.platform.paymentservice.service

import com.simpayx.platform.paymentservice.model.OrderDetails
import com.simpayx.platform.paymentservice.model.PaymentRequest
import com.simpayx.platform.paymentservice.model.PaymentResponse
import com.simpayx.platform.paymentservice.model.PaymentStatus
import com.simpayx.platform.paymentservice.model.SettlementAccount.AccountType.STRIPE
import com.simpayx.platform.paymentservice.repository.FirestoreRepository
import com.simpayx.platform.paymentservice.util.StripeUtil
import com.stripe.model.PaymentIntent
import org.springframework.stereotype.Component


@Component
class StripePaymentService(
        private val firestoreRepository: FirestoreRepository,
        private val settlementService: SettlementService,
        private val stripeUtil: StripeUtil
) : Payment {


    override fun charge(paymentRequest: PaymentRequest): PaymentResponse {
        return paymentRequest.paymentIntentId?.let {
            generateResponse(confirmPayment(paymentRequest))
        } ?: generateResponse(initiatePayment(paymentRequest))
    }

    private fun initiatePayment(paymentRequest: PaymentRequest): PaymentIntent {
        val orderDetails: OrderDetails = firestoreRepository
                .findOrderById(paymentRequest.orderId)
        val settlementAccount = settlementService
                .findByBusinessIdAndMerchantId(orderDetails.businessId, orderDetails.merchantId, STRIPE)
        return stripeUtil
                .createPaymentIntent(orderDetails, paymentRequest, settlementAccount)
    }

    private fun confirmPayment(paymentRequest: PaymentRequest): PaymentIntent {
        val intent: PaymentIntent = stripeUtil.retrievePaymentIntent(paymentRequest)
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
