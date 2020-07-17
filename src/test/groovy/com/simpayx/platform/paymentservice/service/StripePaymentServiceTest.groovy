package com.simpayx.platform.paymentservice.service

import com.simpayx.platform.paymentservice.model.OrderDetails
import com.simpayx.platform.paymentservice.model.PaymentRequest
import com.simpayx.platform.paymentservice.model.PaymentStatus
import com.simpayx.platform.paymentservice.model.SettlementAccount
import com.simpayx.platform.paymentservice.repository.FirestoreRepository
import spock.lang.Specification

import static com.simpayx.platform.paymentservice.stub.PaymentStub.getOrderDetails
import static com.simpayx.platform.paymentservice.stub.PaymentStub.getPaymentResponse
import static com.simpayx.platform.paymentservice.stub.PaymentStub.getSettlementAmount

class StripePaymentServiceTest extends Specification {
    StripePaymentService stripePaymentService
    FirestoreRepository mockFirestoreRepository
    SettlementService mockSettlementService

    def setup(){
        mockFirestoreRepository = Mock(FirestoreRepository)
        mockSettlementService = Mock(SettlementService)
        stripePaymentService = new StripePaymentService("test-stripe-key", 75, mockFirestoreRepository, mockSettlementService)
    }

    def "charge: Should return success payment response when authentication not required"() {
        given:
        def paymentRequest = new PaymentRequest(
                "payment-method-id-123",
                null,
                null,
                "ord-123")
        def paymentResponse = getPaymentResponse()
        OrderDetails orderDetails = getOrderDetails()
        SettlementAccount settlementAccount = getSettlementAmount()
        when:
        def result = stripePaymentService.charge(paymentRequest)
        then:
        1 * mockFirestoreRepository.findOrderById(_) >> orderDetails
        1 * mockSettlementService.findByBusinessIdAndMerchantId(orderDetails.businessId,
                orderDetails.businessId,
                SettlementAccount.AccountType.STRIPE) >> settlementAccount
        result == paymentResponse
    }

    def "charge: Should return incomplete payment response when authentication required"() {
        given:
        def paymentRequest = new PaymentRequest(
                "payment-method-id-123",
                null,
                null,
                "ord-123")
        def paymentResponse = getPaymentResponse()
        paymentResponse.status = PaymentStatus.INCOMPLETE
        paymentResponse.message = "Authentication required"
        OrderDetails orderDetails = getOrderDetails()
        SettlementAccount settlementAccount = getSettlementAmount()
        when:
        def result = stripePaymentService.charge(paymentRequest)
        then:
        1 * mockFirestoreRepository.findOrderById(_) >> orderDetails
        1 * mockSettlementService.findByBusinessIdAndMerchantId(orderDetails.businessId,
                orderDetails.businessId,
                SettlementAccount.AccountType.STRIPE) >> settlementAccount
        result == paymentResponse
    }

    def "charge: Should return success payment response when after authentication"() {
        given:
        def paymentRequest = new PaymentRequest(
                null,
                "payment-intent-id-123",
                null,
                "ord-123")
        def paymentResponse = getPaymentResponse()
        OrderDetails orderDetails = getOrderDetails()
        SettlementAccount settlementAccount = getSettlementAmount()
        when:
        def result = stripePaymentService.charge(paymentRequest)
        then:
        0 * mockFirestoreRepository.findOrderById(_) >> orderDetails
        0 * mockSettlementService.findByBusinessIdAndMerchantId(orderDetails.businessId,
                orderDetails.businessId,
                SettlementAccount.AccountType.STRIPE) >> settlementAccount
        result == paymentResponse
    }
}
