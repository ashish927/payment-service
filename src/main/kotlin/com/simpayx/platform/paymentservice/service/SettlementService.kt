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
        val settlementAccount = SettlementAccount(businessId, SettlementAccount.AccountType.STRIPE)
        settlementAccount.accountId = "acct_1CL24tBI8kGtFpRj"
        settlementAccount.platformFees = 9.9
        return mutableListOf(settlementAccount)
                .filter { it.accountType == accountType }
                .first()
    }
}