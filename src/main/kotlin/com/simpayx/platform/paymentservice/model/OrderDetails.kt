data class OrderDetails(
        var id: String,
        var businessId: String,
        var resourceId: String,
        var info: Info,
        var items: List<Items>,
        var billingInfo: BillingInfo
)

data class Info(
        var server: String,
        var startedAt: String,
        var completedAt: String,
        var status: String
)

data class Items(
        var catalogueId: String,
        var name: String,
        var cataloguePrice: Int,
        var addedAt: String,
        var quantity: Int,
        var offerPrice: Int,
        var state: String,
        var additionalRequest: String
)

