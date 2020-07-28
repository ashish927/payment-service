package com.simpayx.platform.paymentservice.service

import com.simpayx.platform.paymentservice.model.SettlementAccount
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.client.RestTemplate
import spock.lang.Specification

class SettlementServiceTest extends Specification {

    SettlementService settlementService

    RestTemplate restTemplate = Mock {
        SettlementAccount settlementAccount = new SettlementAccount("BI-123", SettlementAccount.AccountType.STRIPE)
        settlementAccount.accountId = "acc_123_456"
        settlementAccount.platformFees = 9.9D
        getForEntity(_ as String, _ as Class<List<SettlementAccount>>, _ as Map<String, ?>) >>
                new ResponseEntity(Collections.singletonList(settlementAccount) as SettlementService.SettlementAccountList, HttpStatus.OK)
    }


    def setup() {
        settlementService = new SettlementService(restTemplate, "test/settlement")
    }

    def "findByBusinessIdAndMerchantId: Should return settlement account details for businessId and merchantd"() {
        given:
        String businessId = "BI-123"
        String merchantId = "MR-123"

        when:
        def result = settlementService.findByBusinessIdAndMerchantId(businessId, merchantId, SettlementAccount.AccountType.STRIPE)

        then:
        result != null
        result.accountId == "acc_123_456"
        result.platformFees == 9.9D
    }
}
