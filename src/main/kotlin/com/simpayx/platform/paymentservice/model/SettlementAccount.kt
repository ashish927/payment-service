package com.simpayx.platform.paymentservice.model

data class SettlementAccount(
        var businessId: String,
        val accountType: AccountType,
        val id: String,
        val accountId: String,
        val platformFees: Double,
        val isActive: Boolean,
        val additionalInfo: MutableMap<String, String>,
        val simPayXFee: Double
) {
    enum class AccountType {
        STRIPE
    }
}



