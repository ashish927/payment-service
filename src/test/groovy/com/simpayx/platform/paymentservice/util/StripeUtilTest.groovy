package com.simpayx.platform.paymentservice.util

import com.simpayx.platform.paymentservice.model.SettlementAccount
import spock.lang.Specification

class StripeUtilTest extends Specification {

    StripeUtil stripeUtil

    def setup() {
        stripeUtil = new StripeUtil("TestKey")
    }

    def "calculateTransferAmount: Scenario 1"() {
        given:
        def totalAmount = 1200l
        def taxableAmount = 1000l
        def platformFees = 2.15d

        def settlementAccount = new SettlementAccount("BID1", SettlementAccount.AccountType.STRIPE)
        settlementAccount.simPayXFee = 4.99
        settlementAccount.fixedFee = 35

        when:
        def result = stripeUtil.calculateTransferAmount(totalAmount, taxableAmount, platformFees, settlementAccount)
        then:
        result == 1085
    }

    def "calculateTransferAmount: Scenario 2"() {
        given:
        def totalAmount = 2400
        def taxableAmount = 2000
        def platformFees = 2.15d
        def settlementAccount = new SettlementAccount("BID1", SettlementAccount.AccountType.STRIPE)
        settlementAccount.simPayXFee = 4.99
        settlementAccount.fixedFee = 35

        when:
        def result = stripeUtil.calculateTransferAmount(totalAmount, taxableAmount, platformFees, settlementAccount)
        then:
        result == 2204
    }

    def "calculateTransferAmount: Zero simpayx platform fee"() {
        given:
        def totalAmount = 2400
        def taxableAmount = 2000
        def platformFees = 0d

        def settlementAccount = new SettlementAccount("BID1", SettlementAccount.AccountType.STRIPE)
        settlementAccount.simPayXFee = 4.99
        settlementAccount.fixedFee = 35

        when:
        def result = stripeUtil.calculateTransferAmount(totalAmount, taxableAmount, platformFees, settlementAccount)
        then:
        result == 2245
    }

}
