package com.simpayx.platform.paymentservice.service

import com.simpayx.platform.paymentservice.model.SettlementAccount
import org.springframework.stereotype.Service

@Service
class SettlementService {

    fun findByBusinessIdAndMerchantId(
            businessId: String,
            merchantId: String,
            accountType: SettlementAccount.AccountType
    ): SettlementAccount {
        val settlementAccount = SettlementAccount(
                businessId,
                SettlementAccount.AccountType.STRIPE
        )
        //TODO: For now service returning test data for Settlement account we will update soon
        settlementAccount.accountId = "acct_1CL24tBI8kGtFpRj"
        settlementAccount.platformFees = 9.9
        return mutableListOf(settlementAccount)
                .first { it.accountType == accountType }
    }
}