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

data class Business(
        var id: String,
        var merchantId: String?
) {

    var platformFees: Double = 0.0
}

