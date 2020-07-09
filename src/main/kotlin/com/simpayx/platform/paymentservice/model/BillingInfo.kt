import com.google.gson.annotations.SerializedName

class BillingInfo {
	@SerializedName("taxes")
	val taxes: List<Taxes>? = null
	@SerializedName("charges")
	val charges: List<Charges>? = null
	@SerializedName("discounts")
	val discounts: List<Discounts>? = null
	@SerializedName("taxableAmount")
	val taxableAmount: Int? = null
	@SerializedName("toatalWithCharges")
	val toatalWithCharges: Int? = null
	@SerializedName("totalWithTax")
	val totalWithTax: Int?= null
	@SerializedName("currency")
	val currency: String? = null
	@SerializedName("paymentMethod")
	val paymentMethod: String? = null
	@SerializedName("paymentStatus")
	val paymentStatus: String? = null
}

data class Discounts (
		@SerializedName("description") val description : String,
		@SerializedName("value") val value : Int
)

data class Taxes (
		@SerializedName("type") val type : String,
		@SerializedName("value") val value : Int
)

data class Charges (
		@SerializedName("type") val type : String,
		@SerializedName("value") val value : Int
)