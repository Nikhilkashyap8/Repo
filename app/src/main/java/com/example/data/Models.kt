package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val OWNER_ADMIN_EMAIL = "dicetechnology6@gmail.com"

val PRODUCT_CATEGORIES = listOf(
    "All",
    "Smartphones",
    "Chargers",
    "Earbuds",
    "Covers",
    "Cables",
    "Accessories"
)

val PRODUCT_WRITE_CATEGORIES = listOf(
    "Smartphones",
    "Chargers",
    "Earbuds",
    "Covers",
    "Cables",
    "Accessories"
)

val PRODUCT_CONDITIONS = listOf(
    "New",
    "Refurbished - Superb",
    "Refurbished - Good"
)

val ORDER_STATUSES = listOf(
    "Pending",
    "Confirmed",
    "Shipped",
    "Delivered",
    "Cancelled"
)

@Keep
@IgnoreExtraProperties
data class Product(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "Smartphones",
    val description: String = "",
    val price: Long = 0L,
    val mrp: Long = 0L,
    val stockCount: Long = 0L,
    val inStock: Boolean = true,
    val condition: String = "New",
    val warranty: String = "",
    val rating: Double = 4.3,
    val ratingCount: Long = 0L,
    val imageUrls: List<String> = emptyList(),
    val freeDelivery: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val discountPercent: Int
        get() = if (mrp > price && mrp > 0) {
            (((mrp - price) * 100.0) / mrp).toInt().coerceIn(0, 99)
        } else 0
}

@Keep
@IgnoreExtraProperties
data class StoreSettings(
    @DocumentId val id: String = "global",
    val codCharge: Long = 49L,
    val freeCodAbove: Long = 1999L,
    val deliveryFee: Long = 40L,
    val freeDeliveryAbove: Long = 499L,
    val announcementText: String = "Free Delivery on orders above ₹499 • Verified Refurbished Phones",
    val whatsappNumber: String = "",
    val storeName: String = "NK Communication",
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun effectiveDeliveryFee(subtotal: Long): Long {
        if (subtotal <= 0L) return 0L
        return if (freeDeliveryAbove in 1..subtotal) 0L else deliveryFee
    }

    fun effectiveCodCharge(subtotal: Long, paymentMode: String): Long {
        if (paymentMode != "COD" || subtotal <= 0L) return 0L
        return if (freeCodAbove in 1..subtotal) 0L else codCharge
    }
}

@Keep
@IgnoreExtraProperties
data class OrderItem(
    val productId: String = "",
    val title: String = "",
    val price: Long = 0L,
    val quantity: Long = 1L,
    val imageUrl: String = ""
)

@Keep
@IgnoreExtraProperties
data class CustomerOrder(
    @DocumentId val id: String = "",
    val orderNumber: String = "",
    val customerName: String = "",
    val phone: String = "",
    val pincode: String = "",
    val address: String = "",
    val cityState: String = "",
    val paymentMode: String = "COD",
    val items: List<OrderItem> = emptyList(),
    val subtotal: Long = 0L,
    val codCharge: Long = 0L,
    val deliveryFee: Long = 0L,
    val totalAmount: Long = 0L,
    val status: String = "Pending",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class CartItem(
    val product: Product,
    val quantity: Int = 1
) {
    val lineTotal: Long get() = product.price * quantity
}
