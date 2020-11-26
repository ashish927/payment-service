package com.simpayx.platform.paymentservice.util

import com.simpayx.platform.paymentservice.model.Business
import com.simpayx.platform.paymentservice.model.OrderDetails
import com.simpayx.platform.paymentservice.model.PaymentRequest
import com.simpayx.platform.paymentservice.model.SettlementAccount
import com.stripe.Stripe
import com.stripe.model.PaymentIntent
import com.stripe.param.PaymentIntentCreateParams
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import kotlin.math.roundToLong

@Component
class StripeUtil(
        @Value("\${stripe.api.key}") private val apiKey: String
) {

    init {
        Stripe.apiKey = apiKey
    }

    fun createPaymentIntent(
            orderDetails: OrderDetails,
            paymentRequest: PaymentRequest,
            settlementAccount: SettlementAccount,
            business: Business
    ): PaymentIntent {
        val totalAmount = orderDetails.billingInfo.finalTotal.toLong()

        val taxableAmount = orderDetails.billingInfo.taxableAmount.toLong()

        val platform=business.businessAttributes.servicePlatforms.find { it.type==orderDetails.type }
        val transferAmount = calculateTransferAmount(
                                            totalAmount,
                                            taxableAmount,
                                            platform!!.platformFees,
                                            settlementAccount)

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

        return PaymentIntent.create(params)
    }

    fun retrievePaymentIntent(paymentRequest: PaymentRequest): PaymentIntent {
        return PaymentIntent.retrieve(paymentRequest.paymentIntentId)
    }

    protected fun calculateTransferAmount(
            totalAmount: Long,
            taxableAmount: Long,
            platformFees: Double,
            settlementAccount: SettlementAccount
    ): Long {
        val transactionFee = (taxableAmount * platformFees)/100
        val simpayxFee = ((totalAmount - transactionFee) * (settlementAccount.simPayXFee /100)) + settlementAccount.fixedFee
        return (totalAmount - simpayxFee - transactionFee).roundToLong()
    }
}