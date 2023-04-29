package com.simpayx.platform.paymentservice.util

import com.simpayx.platform.paymentservice.model.OrderDetails
import com.simpayx.platform.paymentservice.model.SettlementAccount
import com.simpayx.platform.paymentservice.util.paymentProcessor.stripe.PaymentIntentFactory
import spock.lang.Specification

class PaymentIntentFactoryTest extends Specification {

    PaymentIntentFactory paymentIntentFactory

    def setup() {
        paymentIntentFactory = new PaymentIntentFactory("TestKey")
    }

    def "calculateTransferAmount: Scenario 1"() {
        given:
        def platformFees = 2.15d

        def settlementAccount = new SettlementAccount("BID1", SettlementAccount.AccountType.STRIPE)
        settlementAccount.simPayXFee = 4.99
        settlementAccount.fixedFee = 35

        def orderDetails = new OrderDetails("Sample Order details", "Bid1", "MID1", "TestResource",  "USD", 1000,1200, "Online")

        when:
        def result = paymentIntentFactory.calculateTransferAmount(orderDetails, platformFees, settlementAccount)
        then:
        result == 1085
    }

    def "calculateTransferAmount: Scenario 2"() {
        given:
        def platformFees = 2.15d
        def settlementAccount = new SettlementAccount("BID1", SettlementAccount.AccountType.STRIPE)
        settlementAccount.simPayXFee = 4.99
        settlementAccount.fixedFee = 35

        def orderDetails = new OrderDetails("Sample Order details", "Bid1", "MID1", "TestResource",  "USD", 1000,1200, "Online")


        when:
        def result = paymentIntentFactory.calculateTransferAmount(orderDetails, platformFees, settlementAccount)

        then:
        result == 2204
    }

    def "calculateTransferAmount: Zero simpayx platform fee"() {
        given:
        def platformFees = 0d

        def settlementAccount = new SettlementAccount("BID1", SettlementAccount.AccountType.STRIPE)
        settlementAccount.simPayXFee = 4.99
        settlementAccount.fixedFee = 35

        def orderDetails = new OrderDetails("Sample Order details", "Bid1", "MID1", "TestResource",  "USD", 1000,1200, "Online")

        when:
        def result = PaymentIntentFactory.calculateTransferAmount(orderDetails, platformFees, settlementAccount)

        then:
        result == 2245
    }

}
