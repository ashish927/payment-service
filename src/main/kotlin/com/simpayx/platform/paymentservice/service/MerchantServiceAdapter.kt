package com.simpayx.platform.paymentservice.service

import com.simpayx.platform.paymentservice.model.Business
import com.simpayx.platform.paymentservice.model.SettlementAccount
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.client.RestTemplate
import java.util.*
import kotlin.NoSuchElementException
import kotlin.collections.LinkedHashMap

@Service
class MerchantServiceAdapter(
        private val restTemplate: RestTemplate,
        @Value("\${merchant.service.url}") private val merchantServiceBaseUrl: String
) {
    class SettlementAccountList : MutableList<SettlementAccount> by ArrayList()

    fun getSettlementAccount(
            businessId: String,
            merchantId: String,
            accountType: SettlementAccount.AccountType
    ): SettlementAccount {
        val uriVariable = LinkedHashMap<String, String>()
        uriVariable["merchantId"] = merchantId
        uriVariable["businessId"] = businessId

        val settlementAccount = restTemplate
                .getForEntity("$merchantServiceBaseUrl/settlementaccounts", SettlementAccountList::class.java, uriVariable)

        return Optional.ofNullable(settlementAccount.body)
                .map {
                    it.stream()
                            .filter { it.accountType == accountType }
                            .findFirst()
                            .orElse(null)
                }
                .orElseThrow {
                    NoSuchElementException("No settlement account for businessId : $businessId")
                }
    }


    fun getBusiness(
            businessId: String,
            merchantId: String
    ): Business {
        val uriVariable = LinkedHashMap<String, String>()
        uriVariable["merchantId"] = merchantId
        uriVariable["businessId"] = businessId

        val business = restTemplate
                .getForEntity(merchantServiceBaseUrl, Business::class.java, uriVariable)

        return Optional.ofNullable(business.body)
                .orElseThrow {
                    BusinessNotFoundException("No business account found for businessId : $businessId")
                }
    }
}

class BusinessNotFoundException(override val message: String) : Throwable()



