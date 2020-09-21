package com.simpayx.platform.paymentservice.util

import spock.lang.Specification

class StripeUtilTest extends Specification {

    StripeUtil stripeUtil

    def setup(){
        stripeUtil = new StripeUtil("TestKey")
    }

    def"calculateTransferAmount: Scenario 1"(){
        given:
        def totalAmount = 120d
        def taxableAmount = 100d
        def platformFees = 2.15d
        def simpayxCharge = 9.9d
        when:
        def result = stripeUtil.calculateTransferAmount(totalAmount,taxableAmount,platformFees,simpayxCharge)
        then:
        result == 106
    }

    def"calculateTransferAmount: Scenario 2"(){
        given:
        double totalAmount = 44
        double taxableAmount = 35
        double platformFees = 0.0
        double simpayxCharge = 9.9
        when:
        def result = stripeUtil.calculateTransferAmount(totalAmount,taxableAmount,platformFees,simpayxCharge)
        then:
        result == 40
    }

    def"calculateTransferAmount: Scenario 3"(){
        given:
        double totalAmount = 44
        double taxableAmount = 35
        double platformFees = 0.0
        double simpayxCharge = 9.9
        when:
        def result = stripeUtil.calculateTransferAmount(totalAmount,taxableAmount,platformFees,simpayxCharge)
        then:
        result == 48
    }

    def"calculateTransferAmount: Zero simpayx platform fee"(){
        given:
        def totalAmount = 53.51d
        def taxableAmount = 41.85d
        def platformFees = 0d
        def simpayxCharge = 9.9d
        when:
        def result = stripeUtil.calculateTransferAmount(totalAmount,taxableAmount,platformFees,simpayxCharge)
        then:
        result == 216
    }

}
