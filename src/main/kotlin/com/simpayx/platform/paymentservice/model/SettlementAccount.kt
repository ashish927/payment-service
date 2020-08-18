package com.simpayx.platform.paymentservice.model

data class SettlementAccount(
        var businessId: String,
        val accountType: AccountType
) {
    var id: String? = null
    var accountId: String? = null
    var platformFees: Double = 2.15
    var isActive: Boolean = true
    var additionalInfo = mutableMapOf<String, String>()

    enum class AccountType {
        STRIPE
    }
}



