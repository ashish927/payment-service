package com.simpayx.platform.paymentservice.resource

import com.simpayx.platform.paymentservice.model.PaymentRequest
import com.simpayx.platform.paymentservice.model.PaymentResponse
import com.simpayx.platform.paymentservice.model.PaymentStatus
import com.stripe.model.Charge
import com.stripe.model.ChargeCollection
import com.stripe.model.PaymentIntent
import spock.lang.Specification

class PaymentResourceTest extends Specification {
    PaymentService mockPaymentService
    PaymentResource paymentResource

    def setup() {
        mockPaymentService = Mock(PaymentService)
        paymentResource = new PaymentResource(mockPaymentService)
    }

    def "charge: Should return success payment response when authentication not required"() {
        given:
        def paymentRequest = new PaymentRequest("payment-method-id-123", null, null, "ord-123")
        def paymentResponse = getPaymentResponse()
        when:
        def result = paymentResource.charge(paymentRequest)
        then:
        1 * mockPaymentService.charge(paymentRequest) >> paymentResponse
        result == paymentResponse
    }

    def "charge: Should return success payment response when authentication required"() {
        given:
        def paymentRequest = new PaymentRequest("payment-method-id-123", null, null, "ord-123")
        def paymentResponse = getPaymentResponse()
        paymentResponse.status = PaymentStatus.INCOMPLETE
        when:
        def result = paymentResource.charge(paymentRequest)
        then:
        1 * mockPaymentService.charge(paymentRequest) >> paymentResponse
        result == paymentResponse
    }

    private static PaymentResponse getPaymentResponse() {
        def paymentResponse = new PaymentResponse(getPaymentIntent())
        paymentResponse.actionRequired = false
        paymentResponse.message = "Payment complete"
        paymentResponse.status = PaymentStatus.SUCCESS
        return paymentResponse
    }

    private static PaymentIntent getPaymentIntent() {
        PaymentIntent paymentIntent = new PaymentIntent()
        Charge charge = new Charge()
        charge.amount = 1700
        charge.balanceTransaction = "txn-123"
        ChargeCollection chargeCollection = new ChargeCollection()
        chargeCollection.setData(Collections.singletonList(charge))
        paymentIntent.setCharges(chargeCollection)
        paymentIntent.id = "PI-123-345"
        paymentIntent.clientSecret = "CI-1234-8765"
        paymentIntent.paymentMethod = "CARD"
        return paymentIntent
    }

}
