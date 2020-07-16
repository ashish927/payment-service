package com.simpayx.platform.paymentservice.service

import OrderDetails
import com.simpayx.platform.paymentservice.model.PaymentRequest
import com.simpayx.platform.paymentservice.model.PaymentResponse
import com.simpayx.platform.paymentservice.model.PaymentStatus
import com.simpayx.platform.paymentservice.model.SettlementAccount
import com.simpayx.platform.paymentservice.model.SettlementAccount.AccountType.STRIPE
import com.simpayx.platform.paymentservice.repository.FirestoreRepository
import com.stripe.Stripe
import com.stripe.model.PaymentIntent
import com.stripe.param.PaymentIntentCreateParams
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import kotlin.math.roundToLong


@Component
class StripePaymentService(
        @Value("\${stripe.api.key}") private val apiKey: String,
        @Value("\${simpayx.transaction.charge}") private val transactionCharge: Int,
        private val firestoreRepository: FirestoreRepository,
        private val settlementService: SettlementService
) : Payment {

    init {
        Stripe.apiKey = apiKey
    }

    override fun charge(paymentRequest: PaymentRequest): PaymentResponse {
        return paymentRequest.paymentIntentId?.let {
            generateResponse(updatePaymentIntent(paymentRequest))
        } ?: generateResponse(createPaymentIntent(paymentRequest))
    }

    private fun createPaymentIntent(paymentRequest: PaymentRequest): PaymentIntent {
        val orderDetails: OrderDetails = firestoreRepository.findOrderById(paymentRequest.orderId)
        val settlementAccount = settlementService.findByBusinessIdAndMerchantId(
                orderDetails.businessId,
                orderDetails.merchantId,
                STRIPE
        )
        val totalAmount = orderDetails.billingInfo.totalWithTax.toLong()
        val transferAmount = calculateTransferAmount(totalAmount, settlementAccount.platformFees)
        val params = getPaymentIntent(orderDetails, totalAmount, paymentRequest, transferAmount, settlementAccount)
        return PaymentIntent.create(params)
    }

    private fun getPaymentIntent(
            orderDetails: OrderDetails,
            totalAmount: Long,
            paymentRequest: PaymentRequest,
            transferAmount: Long,
            settlementAccount: SettlementAccount
    ): PaymentIntentCreateParams? {
        val params = PaymentIntentCreateParams.builder()
                .setCurrency(orderDetails.billingInfo.currency)
                .setAmount(totalAmount)
                .setPaymentMethod(paymentRequest.paymentMethodId)
                .setConfirm(true)
                .setConfirmationMethod(PaymentIntentCreateParams.ConfirmationMethod.MANUAL)
                .setErrorOnRequiresAction(false)
                .setTransferData(PaymentIntentCreateParams.TransferData.builder()
                        .setAmount(transferAmount)
                        .setDestination(settlementAccount.accountId)
                        .build())
                .putMetadata("orderId", orderDetails.id)
                .putMetadata("businessId", orderDetails.businessId)
                .build()
        return params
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

    private fun calculateTransferAmount(totalAmount: Long, platformFees: Double): Long {
        val simpayxFee = (totalAmount - transactionCharge) * platformFees / 100
        return (totalAmount - simpayxFee - transactionCharge).roundToLong()
    }
}
