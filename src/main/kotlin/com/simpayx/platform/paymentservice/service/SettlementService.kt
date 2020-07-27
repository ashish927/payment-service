package com.simpayx.platform.paymentservice.service

import com.simpayx.platform.paymentservice.model.SettlementAccount
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.client.RestTemplate
import java.util.*
import kotlin.NoSuchElementException
import kotlin.collections.LinkedHashMap

@Service
class SettlementService(
        private val restTemplate: RestTemplate,
        @Value("\${merchant.settlement.service.url}") private val settlementServiceUrl: String
) {

    fun findByBusinessIdAndMerchantId(
            businessId: String,
            merchantId: String,
            accountType: SettlementAccount.AccountType
    ): SettlementAccount {
        val uriVariable = LinkedHashMap<String, String>()
        uriVariable.put("merchantId", merchantId)
        uriVariable.put("businessId", businessId)
        class SettlementAccountList : MutableList<SettlementAccount> by ArrayList()

        val settlementAccount = restTemplate
                .getForEntity(settlementServiceUrl, SettlementAccountList::class.java, uriVariable)


        return Optional.ofNullable(settlementAccount.body)
                .map {
                    it.stream()
                            .filter { it.accountType == accountType }
                            .findFirst()
                            .orElse(null)
                }
                .orElseThrow { NoSuchElementException("No settlement account for businessId : "+businessId) }
    }
}