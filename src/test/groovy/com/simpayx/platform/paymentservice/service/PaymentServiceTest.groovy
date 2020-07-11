package com.simpayx.platform.paymentservice.service

import com.simpayx.platform.paymentservice.model.PaymentRequest
import static com.simpayx.platform.paymentservice.stub.PaymentResponseStub.getPaymentResponse
import com.simpayx.platform.paymentservice.resource.PaymentService
import spock.lang.Specification

class PaymentServiceTest extends Specification{
    StripePaymentService mockStripePaymentService
    PaymentService paymentService

    def setup() {
        mockStripePaymentService = Mock(StripePaymentService)
        paymentService = new PaymentService(mockStripePaymentService)
    }

    def "charge: Should return success payment response"() {
        given:
        def paymentRequest = new PaymentRequest("payment-method-id-123", null, null, "ord-123")
        def paymentResponse = getPaymentResponse()
        when:
        def result = paymentService.charge(paymentRequest)
        then:
        1 * mockStripePaymentService.charge(paymentRequest) >> paymentResponse
        result == paymentResponse
    }
}
