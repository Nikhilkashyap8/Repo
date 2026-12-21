package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CustomerOrder
import com.example.data.Product
import com.example.data.StoreRepository
import com.example.data.StoreSettings
import com.example.data.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Instantiated ONLY when a verified owner (dicetechnology6@gmail.com) is authenticated,
 * keyed by currentUserId so sign-out or account switches cleanly dispose listeners.
 */
class AdminViewModel(
    private val repository: StoreRepository,
    val ownerUid: String
) : ViewModel() {

    val ordersState: StateFlow<UiState<List<CustomerOrder>>> = repository.observeOrdersForOwner()
        .map<List<CustomerOrder>, UiState<List<CustomerOrder>>> { UiState.Success(it) }
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            emit(UiState.Error((fsErr ?: error).message ?: "Failed to load orders."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val productsState: StateFlow<UiState<List<Product>>> = repository.observeProducts()
        .map<List<Product>, UiState<List<Product>>> { UiState.Success(it) }
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            emit(UiState.Error((fsErr ?: error).message ?: "Failed to load products."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val settingsState: StateFlow<StoreSettings> = repository.observeStoreSettings()
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            emit(StoreSettings())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = StoreSettings()
        )

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun clearMessage() {
        _message.value = null
    }

    fun saveProduct(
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
        freeDelivery: Boolean,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.saveProduct(
                productId = productId,
                title = title,
                category = category,
                description = description,
                price = price,
                mrp = mrp,
                stockCount = stockCount,
                inStock = inStock,
                condition = condition,
                warranty = warranty,
                rating = rating,
                ratingCount = ratingCount,
                imageUrls = imageUrls,
                freeDelivery = freeDelivery
            )
            _busy.value = false
            result.onSuccess {
                _message.value = if (productId.isNullOrBlank()) "Product added." else "Product updated."
                onSuccess()
            }.onFailure { err ->
                _message.value = err.message ?: "Failed to save product."
            }
        }
    }

    fun toggleStock(product: Product, inStock: Boolean) {
        viewModelScope.launch {
            val result = repository.toggleProductStock(product, inStock)
            result.onFailure { err ->
                _message.value = err.message ?: "Could not update stock status."
            }
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.deleteProduct(productId)
            _busy.value = false
            result.onSuccess {
                _message.value = "Product deleted."
            }.onFailure { err ->
                _message.value = err.message ?: "Could not delete product."
            }
        }
    }

    fun saveSettings(settings: StoreSettings) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.saveStoreSettings(settings)
            _busy.value = false
            result.onSuccess {
                _message.value = "Store & COD settings saved."
            }.onFailure { err ->
                _message.value = err.message ?: "Could not save settings."
            }
        }
    }

    fun updateOrderStatus(orderId: String, newStatus: String) {
        viewModelScope.launch {
            val result = repository.updateOrderStatus(orderId, newStatus)
            result.onSuccess {
                _message.value = "Order marked as $newStatus."
            }.onFailure { err ->
                _message.value = err.message ?: "Could not update order status."
            }
        }
    }

    fun deleteOrder(orderId: String) {
        viewModelScope.launch {
            val result = repository.deleteOrder(orderId)
            result.onSuccess {
                _message.value = "Order removed."
            }.onFailure { err ->
                _message.value = err.message ?: "Could not delete order."
            }
        }
    }

    fun seedStarterCatalog() {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.seedStarterCatalog()
            _busy.value = false
            result.onSuccess {
                _message.value = "Starter catalog & store settings loaded."
            }.onFailure { err ->
                _message.value = err.message ?: "Could not load starter catalog."
            }
        }
    }
}
