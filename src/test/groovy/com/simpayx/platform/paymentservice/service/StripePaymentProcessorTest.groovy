package com.simpayx.platform.paymentservice.service

import com.simpayx.platform.paymentservice.model.Business
import com.simpayx.platform.paymentservice.model.OrderDetails
import com.simpayx.platform.paymentservice.model.StripePaymentRequest
import com.simpayx.platform.paymentservice.model.PaymentStatus
import com.simpayx.platform.paymentservice.model.SettlementAccount
import com.simpayx.platform.paymentservice.repository.FirestoreRepository
import com.simpayx.platform.paymentservice.util.serviceAdapter.MerchantServiceAdapter
import com.simpayx.platform.paymentservice.util.stripe.StripePaymentProcessor
import com.simpayx.platform.paymentservice.util.stripe.StripeUtil
import com.stripe.model.Charge
import com.stripe.model.ChargeCollection
import com.stripe.model.PaymentIntent
import spock.lang.Specification

import static com.simpayx.platform.paymentservice.stub.PaymentStub.*

class StripePaymentProcessorTest extends Specification {
    StripePaymentProcessor stripePaymentService
    FirestoreRepository mockFirestoreRepository
    MerchantServiceAdapter mockMerchantServiceAdapter
    StripeUtil mockStripeUtil

    def setup() {
        mockFirestoreRepository = Mock(FirestoreRepository)
        mockMerchantServiceAdapter = Mock(MerchantServiceAdapter)
        mockStripeUtil = Mock(StripeUtil)
        stripePaymentService = new StripePaymentProcessor(mockFirestoreRepository, mockMerchantServiceAdapter, mockStripeUtil)
    }

    def "charge: Should return success payment response when authentication not required"() {
        given:
        def paymentRequest = new StripePaymentRequest(
                "payment-method-id-123",
                null,
                null,
                "ord-123")
        def paymentResponse = getPaymentResponse()

        OrderDetails orderDetails = getOrderDetails()

        SettlementAccount settlementAccount = getSettlementAmount()
        Business business = new Business("bid1", "mid1")
        business.platformFees = 0.0

        PaymentIntent paymentIntent = getPaymentIntent()

        when:
        def result = stripePaymentService.charge(paymentRequest)
        then:
        1 * mockFirestoreRepository.findOrderById(_ as String) >> orderDetails
        1 * mockMerchantServiceAdapter.getSettlementAccount(_ as String, _ as String, _ as SettlementAccount.AccountType) >> settlementAccount
        1 * mockMerchantServiceAdapter.getBusiness(_ as String, _ as String) >> business
        1 * mockStripeUtil.createPaymentIntent(_ as OrderDetails, _ as StripePaymentRequest, _ as SettlementAccount, _ as Business) >> paymentIntent

        result.status == PaymentStatus.SUCCESS
        result.intentId != null
        result.message == "Payment complete"

    }


    def "charge: Should return incomplete payment response when authentication required"() {
        given:
        def paymentRequest = new StripePaymentRequest(
                "payment-method-id-123",
                null,
                null,
                "ord-123")
        def paymentResponse = getPaymentResponse()

        OrderDetails orderDetails = getOrderDetails()

        SettlementAccount settlementAccount = getSettlementAmount()
        Business business = new Business("bid1", "mid1")
        business.platformFees = 0.0

        PaymentIntent paymentIntent = getPaymentIntent()

        paymentIntent.status = "requires_action"
        when:
        def result = stripePaymentService.charge(paymentRequest)
        then:
        1 * mockFirestoreRepository.findOrderById(_ as String) >> orderDetails
        1 * mockMerchantServiceAdapter.getSettlementAccount(_ as String, _ as String, _ as SettlementAccount.AccountType) >> settlementAccount
        1 * mockMerchantServiceAdapter.getBusiness(_ as String, _ as String) >> business
        1 * mockStripeUtil.createPaymentIntent(_ as OrderDetails, _ as StripePaymentRequest, _ as SettlementAccount, _ as Business) >> paymentIntent

        result.status == PaymentStatus.INCOMPLETE
        result.intentId != null
        result.message == "Authentication required"

    }

    def "charge: Should return success payment response when after authentication and confirm payment"() {
        given:
        def paymentRequest = new StripePaymentRequest(
                null,
                "PI-123-345",
                null,
                "ord-123")
        OrderDetails orderDetails = getOrderDetails()
        SettlementAccount settlementAccount = getSettlementAmount()
        PaymentIntent paymentIntent = Mock(PaymentIntent)
        Charge charge = new Charge()
        charge.setAmount(1700L)
        charge.setBalanceTransaction("txn-123")
        ChargeCollection chargeCollection = Mock(ChargeCollection)
        chargeCollection.setData(Collections.singletonList(charge))
        paymentIntent.setCharges(chargeCollection)

        when:
        def result = stripePaymentService.charge(paymentRequest)
        then:
        0 * mockFirestoreRepository.findOrderById(_ as String) >> orderDetails
        0 * mockMerchantServiceAdapter.getSettlementAccount(_ as String, _ as String, _ as SettlementAccount.AccountType) >> settlementAccount
        1 * mockStripeUtil.retrievePaymentIntent( _ as StripePaymentRequest) >> paymentIntent
        1 * paymentIntent.confirm() >> paymentIntent
        2 * paymentIntent.getCharges() >> chargeCollection
        1 * paymentIntent.getCharges().getData() >> Collections.singletonList(charge)
        1 * paymentIntent.getId() >> "PI-123-345"
        1 * paymentIntent.getClientSecret() >> "test-secret"
        1 * paymentIntent.getPaymentMethod() >> "card"
        1 * paymentIntent.getStatus() >> "succeeded"

        result.status == PaymentStatus.SUCCESS
        result.intentId == paymentRequest.intentId
        result.message == "Payment complete"
    }
}
