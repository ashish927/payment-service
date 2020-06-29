package com.simpayx.platform.paymentservice.model

data class InvoiceItem(
        val itemId: String,
        val customization: Map<String, String>
)
data class Invoice(
        val items: List<InvoiceItem>? ,
        val businessId: String,
        val orderId: String
){
    var invoiceAmount: Long = -1
}