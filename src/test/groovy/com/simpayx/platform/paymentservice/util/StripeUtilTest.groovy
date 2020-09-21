package com.simpayx.platform.paymentservice.util

import spock.lang.Specification

class StripeUtilTest extends Specification {

    StripeUtil stripeUtil

    def setup(){
        stripeUtil = new StripeUtil("TestKey")
    }

    def"calculateTransferAmount: Scenario 1"(){
        given:
        def totalAmount = 120l
        def taxableAmount = 100l
        def platformFees = 2.15d
        def simpayxCharge = 9.9d
        when:
        def result = stripeUtil.calculateTransferAmount(totalAmount,taxableAmount,platformFees,simpayxCharge)
        then:
        result == 106
    }

    def"calculateTransferAmount: Scenario 2"(){
        given:
        def totalAmount = 240
        def taxableAmount = 200
        def platformFees = 2.15d
        def simpayxCharge = 9.9d
        when:
        def result = stripeUtil.calculateTransferAmount(totalAmount,taxableAmount,platformFees,simpayxCharge)
        then:
        result == 212
    }

    def"calculateTransferAmount: Zero simpayx platform fee"(){
        given:
        def totalAmount = 240
        def taxableAmount = 200
        def platformFees = 0d
        def simpayxCharge = 9.9d
        when:
        def result = stripeUtil.calculateTransferAmount(totalAmount,taxableAmount,platformFees,simpayxCharge)
        then:
        result == 216
    }

}
