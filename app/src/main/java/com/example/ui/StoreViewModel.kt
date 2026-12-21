package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CartItem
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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StoreViewModel(
    private val repository: StoreRepository
) : ViewModel() {

    val productsState: StateFlow<UiState<List<Product>>> = repository.observeProducts()
        .map<List<Product>, UiState<List<Product>>> { UiState.Success(it) }
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            emit(UiState.Error((fsErr ?: error).message ?: "Could not load products."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val storeSettings: StateFlow<StoreSettings> = repository.observeStoreSettings()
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

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    val filteredProducts: StateFlow<UiState<List<Product>>> = combine(
        productsState,
        searchQuery,
        selectedCategory
    ) { state, query, category ->
        when (state) {
            is UiState.Loading -> UiState.Loading
            is UiState.Error -> state
            is UiState.Success -> {
                val q = query.trim().lowercase()
                val filtered = state.data.filter { product ->
                    val matchesCategory = category == "All" ||
                        product.category.equals(category, ignoreCase = true)
                    val matchesQuery = q.isEmpty() ||
                        product.title.lowercase().contains(q) ||
                        product.category.lowercase().contains(q) ||
                        product.condition.lowercase().contains(q) ||
                        product.description.lowercase().contains(q)
                    matchesCategory && matchesQuery
                }
                UiState.Success(filtered)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = UiState.Loading
    )

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    val cartBadgeCount: StateFlow<Int> = cartItems
        .map { items -> items.sumOf { it.quantity } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = 0
        )

    private val _isPlacingOrder = MutableStateFlow(false)
    val isPlacingOrder: StateFlow<Boolean> = _isPlacingOrder.asStateFlow()

    private val _checkoutError = MutableStateFlow<String?>(null)
    val checkoutError: StateFlow<String?> = _checkoutError.asStateFlow()

    private val _confirmedOrder = MutableStateFlow<CustomerOrder?>(null)
    val confirmedOrder: StateFlow<CustomerOrder?> = _confirmedOrder.asStateFlow()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun addToCart(product: Product, quantity: Int = 1) {
        if (!product.inStock) return
        _cartItems.update { current ->
            val existing = current.find { it.product.id == product.id }
            if (existing != null) {
                val maxQty = product.stockCount.toInt().coerceAtLeast(1).coerceAtMost(10)
                current.map {
                    if (it.product.id == product.id) {
                        it.copy(quantity = (it.quantity + quantity).coerceAtMost(maxQty))
                    } else it
                }
            } else {
                current + CartItem(product = product, quantity = quantity.coerceAtLeast(1))
            }
        }
    }

    fun updateCartQuantity(productId: String, newQty: Int) {
        _cartItems.update { current ->
            if (newQty <= 0) {
                current.filterNot { it.product.id == productId }
            } else {
                current.map { item ->
                    if (item.product.id == productId) {
                        val maxQty = item.product.stockCount.toInt().coerceAtLeast(1).coerceAtMost(10)
                        item.copy(quantity = newQty.coerceIn(1, maxQty))
                    } else item
                }
            }
        }
    }

    fun removeFromCart(productId: String) {
        _cartItems.update { current -> current.filterNot { it.product.id == productId } }
    }

    fun clearCheckoutError() {
        _checkoutError.value = null
    }

    fun clearConfirmedOrder() {
        _confirmedOrder.value = null
    }

    fun placeOrder(
        customerName: String,
        phone: String,
        pincode: String,
        address: String,
        cityState: String,
        paymentMode: String,
        onSuccess: (CustomerOrder) -> Unit
    ) {
        val items = _cartItems.value
        if (items.isEmpty()) {
            _checkoutError.value = "Your cart is empty."
            return
        }
        if (_isPlacingOrder.value) return

        viewModelScope.launch {
            _isPlacingOrder.value = true
            _checkoutError.value = null
            val result = repository.placeOrder(
                customerName = customerName,
                phone = phone,
                pincode = pincode,
                address = address,
                cityState = cityState,
                paymentMode = paymentMode,
                cartItems = items,
                settings = storeSettings.value
            )
            _isPlacingOrder.value = false
            result.onSuccess { order ->
                _confirmedOrder.value = order
                _cartItems.value = emptyList()
                onSuccess(order)
            }.onFailure { err ->
                _checkoutError.value = err.message ?: "Could not place order. Please try again."
            }
        }
    }
}
