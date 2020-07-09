import com.google.gson.annotations.SerializedName

class OrderDetails{
	@SerializedName("id") val id : String? = null
	@SerializedName("businessId") val businessId : String? = null
	@SerializedName("resourceId") val resourceId : String? = null
	@SerializedName("info") val info : Info? = null
	@SerializedName("items") val items : List<Items>? = null
	@SerializedName("billingInfo") val billingInfo : BillingInfo? = null
}

data class Info (

		@SerializedName("server") val server : String,
		@SerializedName("startedAt") val startedAt : String,
		@SerializedName("completedAt") val completedAt : String,
		@SerializedName("status") val status : String
)

data class Items (
		@SerializedName("catalogueId") val catalogueId : String,
		@SerializedName("name") val name : String,
		@SerializedName("cataloguePrice") val cataloguePrice : Int,
		@SerializedName("addedAt") val addedAt : String,
		@SerializedName("quantity") val quantity : Int,
		@SerializedName("offerPrice") val offerPrice : Int,
		@SerializedName("state") val state : String,
		@SerializedName("additionalRequest") val additionalRequest : String
)
