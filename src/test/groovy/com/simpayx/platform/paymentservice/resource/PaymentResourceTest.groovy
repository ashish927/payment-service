package com.simpayx.platform.paymentservice.resource

import com.simpayx.platform.paymentservice.model.PaymentRequest
import com.simpayx.platform.paymentservice.model.PaymentStatus
import spock.lang.Specification

import static com.simpayx.platform.paymentservice.stub.PaymentStub.getPaymentResponse

class PaymentResourceTest extends Specification {
    PaymentService mockPaymentService
    PaymentResource paymentResource

    def setup() {
        mockPaymentService = Mock(PaymentService)
        paymentResource = new PaymentResource(mockPaymentService)
    }

    def "charge: Should return success payment response when authentication not required"() {
        given:
        def paymentRequest = new PaymentRequest(
                "payment-method-id-123",
                null,
                null,
                "ord-123")
        def paymentResponse = getPaymentResponse()
        when:
        def result = paymentResource.charge(paymentRequest)
        then:
        1 * mockPaymentService.charge(paymentRequest) >> paymentResponse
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
        when:
        def result = paymentResource.charge(paymentRequest)
        then:
        1 * mockPaymentService.charge(paymentRequest) >> paymentResponse
        result == paymentResponse
    }

    def "charge: Should return success payment response when request comes after authentication with PaymentIntentId"() {
        given:
        def paymentRequest = new PaymentRequest(
                null,
                "payment-intent-id-123",
                null,
                "ord-123")
        def paymentResponse = getPaymentResponse()
        when:
        def result = paymentResource.charge(paymentRequest)
        then:
        1 * mockPaymentService.charge(paymentRequest) >> paymentResponse
        result == paymentResponse
    }


}
