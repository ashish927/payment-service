package com.simpayx.platform.paymentservice.stub

import com.simpayx.platform.paymentservice.model.PaymentResponse
import com.simpayx.platform.paymentservice.model.PaymentStatus
import com.stripe.model.Charge
import com.stripe.model.ChargeCollection
import com.stripe.model.PaymentIntent

class PaymentResponseStub {

    static PaymentResponse getPaymentResponse() {
        def paymentResponse = new PaymentResponse(getPaymentIntent())
        paymentResponse.actionRequired = false
        paymentResponse.message = "Payment complete"
        paymentResponse.status = PaymentStatus.SUCCESS
        return paymentResponse
    }

    static PaymentIntent getPaymentIntent() {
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
