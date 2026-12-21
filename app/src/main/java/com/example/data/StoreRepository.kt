package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class StoreRepository(private val db: FirebaseFirestore?) {

    val isFirebaseReady: Boolean get() = db != null
    private val auth get() = if (db != null) Firebase.auth else null

    private val productsCol get() = checkNotNull(db) { "Firebase is not configured in this build." }.collection("products")
    private val settingsDoc get() = checkNotNull(db) { "Firebase is not configured in this build." }.collection("store_settings").document("global")
    private val ordersCol get() = checkNotNull(db) { "Firebase is not configured in this build." }.collection("orders")

    private fun requireOwnerAuth(): String {
        val currentAuth = auth
            ?: throw IllegalStateException("Firebase is not configured in this build (missing google-services.json).")
        val user = currentAuth.currentUser
            ?: throw IllegalStateException("Please sign in with Google as the store owner.")
        if (!isVerifiedOwner(user)) {
            throw SecurityException("Access denied. Only $OWNER_ADMIN_EMAIL can perform admin actions.")
        }
        return user.uid
    }

    // ---- Public Storefront Streams ----

    fun observeProducts(): Flow<List<Product>> {
        if (db == null) return flowOf(emptyList())
        return productsCol.snapshots()
            .map { snapshot ->
                snapshot.toObjects(Product::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                handleFirestoreError(fsErr ?: error, OperationType.LIST, "products")
                throw error
            }
    }

    fun observeStoreSettings(): Flow<StoreSettings> {
        if (db == null) return flowOf(StoreSettings())
        return settingsDoc.snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(StoreSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: StoreSettings()
                } else {
                    StoreSettings()
                }
            }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                handleFirestoreError(fsErr ?: error, OperationType.GET, "store_settings/global")
                throw error
            }
    }

    // ---- Owner-Only Orders Stream ----

    fun observeOrdersForOwner(): Flow<List<CustomerOrder>> {
        if (db == null) return flowOf(emptyList())
        return ordersCol.snapshots()
            .map { snapshot ->
                snapshot.toObjects(CustomerOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                if (isVerifiedOwner(auth?.currentUser)) {
                    handleFirestoreError(fsErr ?: error, OperationType.LIST, "orders")
                }
                throw error
            }
    }

    // ---- Public Order Creation ----

    suspend fun placeOrder(
        customerName: String,
        phone: String,
        pincode: String,
        address: String,
        cityState: String,
        paymentMode: String,
        cartItems: List<CartItem>,
        settings: StoreSettings
    ): Result<CustomerOrder> {
        if (db == null) {
            return Result.failure(IllegalStateException("Firebase is not configured in this build (missing google-services.json)."))
        }
        val docRef = ordersCol.document()
        return try {
            val cleanName = customerName.trim()
            val cleanPhone = phone.filter { it.isDigit() }
            val cleanPincode = pincode.filter { it.isDigit() }
            val cleanAddress = address.trim()
            val cleanCityState = cityState.trim()

            require(cleanName.length in 2..100) { "Enter a valid full name (2-100 characters)." }
            require(cleanPhone.matches(Regex("^[0-9]{10}$"))) { "Enter a valid 10-digit mobile number." }
            require(cleanPincode.matches(Regex("^[0-9]{6}$"))) { "Enter a valid 6-digit pincode." }
            require(cleanAddress.length in 5..400) { "Enter a complete delivery address." }
            require(cleanCityState.length in 2..120) { "Enter your city and state." }
            require(paymentMode == "COD" || paymentMode == "Prepaid") { "Invalid payment mode." }
            require(cartItems.isNotEmpty() && cartItems.size <= 25) { "Cart must contain 1 to 25 items." }

            val subtotal = cartItems.sumOf { it.product.price * it.quantity }
            val deliveryFee = settings.effectiveDeliveryFee(subtotal)
            val codCharge = settings.effectiveCodCharge(subtotal, paymentMode)
            val totalAmount = subtotal + deliveryFee + codCharge

            val orderItems = cartItems.map { item ->
                OrderItem(
                    productId = item.product.id.ifBlank { "item" },
                    title = item.product.title.take(120),
                    price = item.product.price,
                    quantity = item.quantity.toLong(),
                    imageUrl = item.product.imageUrls.firstOrNull().orEmpty().take(600)
                )
            }

            val itemsPayload = orderItems.map { item ->
                mapOf(
                    "productId" to item.productId,
                    "title" to item.title,
                    "price" to item.price,
                    "quantity" to item.quantity,
                    "imageUrl" to item.imageUrl
                )
            }

            val dateStamp = SimpleDateFormat("yyMMdd", Locale.US).format(Date())
            val suffix = Random.nextInt(1000, 9999)
            val orderNumber = "NK-$dateStamp-$suffix"

            val payload = mapOf(
                "orderNumber" to orderNumber,
                "customerName" to cleanName,
                "phone" to cleanPhone,
                "pincode" to cleanPincode,
                "address" to cleanAddress,
                "cityState" to cleanCityState,
                "paymentMode" to paymentMode,
                "items" to itemsPayload,
                "subtotal" to subtotal,
                "codCharge" to codCharge,
                "deliveryFee" to deliveryFee,
                "totalAmount" to totalAmount,
                "status" to "Pending",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            docRef.set(payload).await()

            Result.success(
                CustomerOrder(
                    id = docRef.id,
                    orderNumber = orderNumber,
                    customerName = cleanName,
                    phone = cleanPhone,
                    pincode = cleanPincode,
                    address = cleanAddress,
                    cityState = cleanCityState,
                    paymentMode = paymentMode,
                    items = orderItems,
                    subtotal = subtotal,
                    codCharge = codCharge,
                    deliveryFee = deliveryFee,
                    totalAmount = totalAmount,
                    status = "Pending"
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    // ---- Owner-Only Product CRUD ----

    suspend fun saveProduct(
        productId: String?,
        title: String,
        category: String,
        description: String,
        price: Long,
        mrp: Long,
        stockCount: Long,
        inStock: Boolean,
        condition: String,
        warranty: String,
        rating: Double,
        ratingCount: Long,
        imageUrls: List<String>,
        freeDelivery: Boolean
    ): Result<Unit> {
        if (db == null) {
            return Result.failure(IllegalStateException("Firebase is not configured in this build (missing google-services.json)."))
        }
        val isCreate = productId.isNullOrBlank()
        val docRef = if (isCreate) productsCol.document() else productsCol.document(productId)
        return try {
            requireOwnerAuth()
            val cleanTitle = title.trim()
            val cleanDesc = description.trim()
            val cleanWarranty = warranty.trim()
            val cleanImages = imageUrls.map { it.trim() }.filter { it.isNotEmpty() }.take(8)

            require(cleanTitle.length in 2..120) { "Product title must be 2–120 characters." }
            require(category in PRODUCT_WRITE_CATEGORIES) { "Invalid category selected." }
            require(cleanDesc.length <= 2000) { "Description must be under 2000 characters." }
            require(price in 1L..500_000L) { "Price must be between ₹1 and ₹5,00,000." }
            require(mrp in price..1_000_000L) { "MRP must be greater than or equal to selling price." }
            require(stockCount in 0L..10_000L) { "Stock count must be 0–10,000." }
            require(condition in PRODUCT_CONDITIONS) { "Invalid condition selected." }
            require(cleanWarranty.length <= 100) { "Warranty text must be under 100 characters." }

            val clampedRating = rating.coerceIn(0.0, 5.0)
            val clampedCount = ratingCount.coerceIn(0L, 100_000L)

            if (isCreate) {
                val payload = mapOf(
                    "title" to cleanTitle,
                    "category" to category,
                    "description" to cleanDesc,
                    "price" to price,
                    "mrp" to mrp,
                    "stockCount" to stockCount,
                    "inStock" to inStock,
                    "condition" to condition,
                    "warranty" to cleanWarranty,
                    "rating" to clampedRating,
                    "ratingCount" to clampedCount,
                    "imageUrls" to cleanImages,
                    "freeDelivery" to freeDelivery,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val updates = mapOf(
                    "title" to cleanTitle,
                    "category" to category,
                    "description" to cleanDesc,
                    "price" to price,
                    "mrp" to mrp,
                    "stockCount" to stockCount,
                    "inStock" to inStock,
                    "condition" to condition,
                    "warranty" to cleanWarranty,
                    "rating" to clampedRating,
                    "ratingCount" to clampedCount,
                    "imageUrls" to cleanImages,
                    "freeDelivery" to freeDelivery,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (isCreate) OperationType.CREATE else OperationType.UPDATE,
                docRef.path
            )
            Result.failure(e)
        }
    }

    suspend fun toggleProductStock(product: Product, inStock: Boolean): Result<Unit> {
        if (db == null) {
            return Result.failure(IllegalStateException("Firebase is not configured in this build (missing google-services.json)."))
        }
        val docRef = productsCol.document(product.id)
        return try {
            requireOwnerAuth()
            require(product.id.isNotBlank()) { "Invalid product ID." }
            docRef.update(
                mapOf(
                    "inStock" to inStock,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteProduct(productId: String): Result<Unit> {
        if (db == null) {
            return Result.failure(IllegalStateException("Firebase is not configured in this build (missing google-services.json)."))
        }
        val docRef = productsCol.document(productId)
        return try {
            requireOwnerAuth()
            require(productId.isNotBlank()) { "Invalid product ID." }
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    // ---- Owner-Only Store Settings ----

    suspend fun saveStoreSettings(settings: StoreSettings): Result<Unit> {
        if (db == null) {
            return Result.failure(IllegalStateException("Firebase is not configured in this build (missing google-services.json)."))
        }
        return try {
            requireOwnerAuth()
            val cleanAnnouncement = settings.announcementText.trim().take(180)
            val cleanWhatsapp = settings.whatsappNumber.filter { it.isDigit() }.take(15)
            val cleanName = settings.storeName.trim().ifBlank { "NK Communication" }.take(80)

            require(settings.codCharge in 0L..1000L) { "COD charge must be ₹0–₹1,000." }
            require(settings.freeCodAbove in 0L..100_000L) { "Free COD threshold must be ₹0–₹1,00,000." }
            require(settings.deliveryFee in 0L..1000L) { "Delivery fee must be ₹0–₹1,000." }
            require(settings.freeDeliveryAbove in 0L..100_000L) { "Free delivery threshold must be ₹0–₹1,00,000." }

            val payload = mapOf(
                "codCharge" to settings.codCharge,
                "freeCodAbove" to settings.freeCodAbove,
                "deliveryFee" to settings.deliveryFee,
                "freeDeliveryAbove" to settings.freeDeliveryAbove,
                "announcementText" to cleanAnnouncement,
                "whatsappNumber" to cleanWhatsapp,
                "storeName" to cleanName,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            settingsDoc.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, settingsDoc.path)
            Result.failure(e)
        }
    }

    // ---- Owner-Only Order Management ----

    suspend fun updateOrderStatus(orderId: String, newStatus: String): Result<Unit> {
        if (db == null) {
            return Result.failure(IllegalStateException("Firebase is not configured in this build (missing google-services.json)."))
        }
        val docRef = ordersCol.document(orderId)
        return try {
            requireOwnerAuth()
            require(orderId.isNotBlank()) { "Invalid order ID." }
            require(newStatus in ORDER_STATUSES) { "Invalid order status." }
            docRef.update(
                mapOf(
                    "status" to newStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteOrder(orderId: String): Result<Unit> {
        if (db == null) {
            return Result.failure(IllegalStateException("Firebase is not configured in this build (missing google-services.json)."))
        }
        val docRef = ordersCol.document(orderId)
        return try {
            requireOwnerAuth()
            require(orderId.isNotBlank()) { "Invalid order ID." }
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            Result.failure(e)
        }
    }

    /**
     * Owner-only helper to quickly populate starter mobile phone & accessory listings
     * using bundled studio photography so the owner can test or customize immediately.
     */
    suspend fun seedStarterCatalog(): Result<Unit> {
        val firestore = db
            ?: return Result.failure(IllegalStateException("Firebase is not configured in this build (missing google-services.json)."))
        return try {
            requireOwnerAuth()
            val starters = listOf(
                Triple("nk_iphone13_128", "iPhone 13 128GB (Midnight)", "Smartphones") to mapOf(
                    "description" to "32-point quality checked refurbished flagship. 85%+ battery health, spotless display, unlocked for all Indian 5G networks. Includes box & charging cable.",
                    "price" to 34999L,
                    "mrp" to 59900L,
                    "stockCount" to 6L,
                    "inStock" to true,
                    "condition" to "Refurbished - Superb",
                    "warranty" to "6 Months Store Warranty",
                    "rating" to 4.6,
                    "ratingCount" to 184L,
                    "imageUrls" to listOf("drawable:img_prod_smartphone", "drawable:img_hero_smartphones"),
                    "freeDelivery" to true
                ),
                Triple("nk_s23_256", "Galaxy S23 5G 256GB (Phantom)", "Smartphones") to mapOf(
                    "description" to "Flagship AMOLED 120Hz display, Snapdragon 8 Gen 2 performance, triple pro camera. Tested by certified NK Communication technicians.",
                    "price" to 37499L,
                    "mrp" to 74999L,
                    "stockCount" to 4L,
                    "inStock" to true,
                    "condition" to "Refurbished - Superb",
                    "warranty" to "6 Months Store Warranty",
                    "rating" to 4.5,
                    "ratingCount" to 96L,
                    "imageUrls" to listOf("drawable:img_hero_smartphones", "drawable:img_prod_smartphone"),
                    "freeDelivery" to true
                ),
                Triple("nk_tws_pro", "AirBuds Pro ANC Wireless Earbuds", "Earbuds") to mapOf(
                    "description" to "Active Noise Cancellation, 36-hour total playtime with fast Type-C charging case, deep bass 13mm drivers, and IPX5 sweat resistance.",
                    "price" to 1299L,
                    "mrp" to 3499L,
                    "stockCount" to 25L,
                    "inStock" to true,
                    "condition" to "New",
                    "warranty" to "1 Year Brand Warranty",
                    "rating" to 4.3,
                    "ratingCount" to 342L,
                    "imageUrls" to listOf("drawable:img_prod_earbuds", "drawable:img_hero_accessories"),
                    "freeDelivery" to true
                ),
                Triple("nk_gan_65w", "65W GaN Dual-Port Fast Charger", "Chargers") to mapOf(
                    "description" to "Ultra-compact PD 3.0 & PPS wall adapter. Charges iPhone, Samsung, OnePlus, and laptops safely with surge & heat protection.",
                    "price" to 899L,
                    "mrp" to 1999L,
                    "stockCount" to 30L,
                    "inStock" to true,
                    "condition" to "New",
                    "warranty" to "6 Months Replacement Warranty",
                    "rating" to 4.4,
                    "ratingCount" to 215L,
                    "imageUrls" to listOf("drawable:img_hero_accessories"),
                    "freeDelivery" to true
                ),
                Triple("nk_cable_braided", "100W Braided USB-C to C Cable (1.5m)", "Cables") to mapOf(
                    "description" to "Tangle-free nylon braided fast charging and data sync cable with reinforced alloy connectors rated for 15,000+ bends.",
                    "price" to 299L,
                    "mrp" to 699L,
                    "stockCount" to 60L,
                    "inStock" to true,
                    "condition" to "New",
                    "warranty" to "6 Months Warranty",
                    "rating" to 4.2,
                    "ratingCount" to 428L,
                    "imageUrls" to listOf("drawable:img_hero_accessories"),
                    "freeDelivery" to false
                ),
                Triple("nk_case_silicone", "Matte MagSafe Silicone Back Cover", "Covers") to mapOf(
                    "description" to "Soft microfiber inner lining, raised camera lip protection, slim anti-yellowing grip engineered for everyday drop safety.",
                    "price" to 399L,
                    "mrp" to 999L,
                    "stockCount" to 40L,
                    "inStock" to true,
                    "condition" to "New",
                    "warranty" to "No Warranty",
                    "rating" to 4.4,
                    "ratingCount" to 159L,
                    "imageUrls" to listOf("drawable:img_hero_accessories"),
                    "freeDelivery" to false
                )
            )

            val batch = db.batch()
            starters.forEach { (meta, fields) ->
                val (id, title, category) = meta
                val docRef = productsCol.document(id)
                val fullData = HashMap<String, Any>(fields)
                fullData["title"] = title
                fullData["category"] = category
                fullData["createdAt"] = FieldValue.serverTimestamp()
                fullData["updatedAt"] = FieldValue.serverTimestamp()
                batch.set(docRef, fullData)
            }
            batch.set(
                settingsDoc,
                mapOf(
                    "codCharge" to 49L,
                    "freeCodAbove" to 1999L,
                    "deliveryFee" to 40L,
                    "freeDeliveryAbove" to 499L,
                    "announcementText" to "Cash on Delivery Available Across India • 6-Month Warranty on Refurbished Phones",
                    "whatsappNumber" to "",
                    "storeName" to "NK Communication",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "products/starter_batch")
            Result.failure(e)
        }
    }
}
