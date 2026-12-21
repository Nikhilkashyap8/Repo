package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.Product
import com.example.data.StoreRepository
import com.example.data.authStateFlow
import com.example.data.isVerifiedOwner
import com.example.ui.AdminViewModel
import com.example.ui.StoreViewModel
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AdminLoginScreen
import com.example.ui.screens.CartCheckoutScreen
import com.example.ui.screens.OrderConfirmationScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.StorefrontScreen
import com.example.ui.theme.NKCommunicationTheme
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.flowOf

sealed interface AppScreen {
    data object Storefront : AppScreen
    data class ProductDetail(val product: Product) : AppScreen
    data object CartCheckout : AppScreen
    data object OrderConfirmed : AppScreen
    data object AdminGate : AppScreen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NKCommunicationTheme {
                NkAppRoot()
            }
        }
    }
}

@Composable
private fun NkAppRoot() {
    val context = LocalContext.current
    val firebaseReady = remember(context) {
        try {
            FirebaseApp.getApps(context).isNotEmpty() || FirebaseApp.initializeApp(context) != null
        } catch (_: Exception) {
            false
        }
    }
    val auth = remember(firebaseReady) { if (firebaseReady) Firebase.auth else null }
    val currentUser by (auth?.authStateFlow() ?: remember { flowOf(null) })
        .collectAsStateWithLifecycle(initialValue = auth?.currentUser)

    val storeViewModel: StoreViewModel = viewModel(
        key = "public_storefront",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = if (firebaseReady) {
                    val dbId = app.getString(R.string.firestore_database_id)
                    FirebaseFirestore.getInstance(dbId)
                } else null
                StoreViewModel(StoreRepository(db))
            }
        }
    )

    val filteredProducts by storeViewModel.filteredProducts.collectAsStateWithLifecycle()
    val settings by storeViewModel.storeSettings.collectAsStateWithLifecycle()
    val searchQuery by storeViewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by storeViewModel.selectedCategory.collectAsStateWithLifecycle()
    val cartItems by storeViewModel.cartItems.collectAsStateWithLifecycle()
    val cartBadgeCount by storeViewModel.cartBadgeCount.collectAsStateWithLifecycle()
    val isPlacingOrder by storeViewModel.isPlacingOrder.collectAsStateWithLifecycle()
    val checkoutError by storeViewModel.checkoutError.collectAsStateWithLifecycle()
    val confirmedOrder by storeViewModel.confirmedOrder.collectAsStateWithLifecycle()

    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Storefront) }

    when (val screen = currentScreen) {
        is AppScreen.Storefront -> {
            StorefrontScreen(
                productsState = filteredProducts,
                settings = settings,
                searchQuery = searchQuery,
                selectedCategory = selectedCategory,
                cartCount = cartBadgeCount,
                onSearchChange = storeViewModel::updateSearchQuery,
                onCategorySelect = storeViewModel::selectCategory,
                onProductClick = { product -> currentScreen = AppScreen.ProductDetail(product) },
                onCartClick = { currentScreen = AppScreen.CartCheckout },
                onAdminLoginClick = { currentScreen = AppScreen.AdminGate }
            )
        }

        is AppScreen.ProductDetail -> {
            ProductDetailScreen(
                product = screen.product,
                settings = settings,
                cartCount = cartBadgeCount,
                onBack = { currentScreen = AppScreen.Storefront },
                onCartClick = { currentScreen = AppScreen.CartCheckout },
                onAddToCart = {
                    storeViewModel.addToCart(screen.product, 1)
                },
                onBuyNow = {
                    storeViewModel.addToCart(screen.product, 1)
                    currentScreen = AppScreen.CartCheckout
                }
            )
        }

        is AppScreen.CartCheckout -> {
            CartCheckoutScreen(
                cartItems = cartItems,
                settings = settings,
                isPlacingOrder = isPlacingOrder,
                errorMessage = checkoutError,
                onBack = { currentScreen = AppScreen.Storefront },
                onQuantityChange = storeViewModel::updateCartQuantity,
                onRemoveItem = storeViewModel::removeFromCart,
                onClearError = storeViewModel::clearCheckoutError,
                onPlaceOrder = { name, phone, pincode, address, cityState, paymentMode ->
                    storeViewModel.placeOrder(
                        customerName = name,
                        phone = phone,
                        pincode = pincode,
                        address = address,
                        cityState = cityState,
                        paymentMode = paymentMode,
                        onSuccess = {
                            currentScreen = AppScreen.OrderConfirmed
                        }
                    )
                }
            )
        }

        is AppScreen.OrderConfirmed -> {
            val order = confirmedOrder
            if (order != null) {
                OrderConfirmationScreen(
                    order = order,
                    settings = settings,
                    onContinueShopping = {
                        storeViewModel.clearConfirmedOrder()
                        currentScreen = AppScreen.Storefront
                    }
                )
            } else {
                currentScreen = AppScreen.Storefront
            }
        }

        is AppScreen.AdminGate -> {
            // Strict owner-only access gate: non-owners & unauthenticated users are blocked at login screen
            val user = currentUser
            if (isVerifiedOwner(user)) {
                val ownerUid = user!!.uid
                key(ownerUid) {
                    val adminViewModel: AdminViewModel = viewModel(
                        key = ownerUid,
                        factory = viewModelFactory {
                            initializer {
                                val app = checkNotNull(this[APPLICATION_KEY])
                                val dbId = app.getString(R.string.firestore_database_id)
                                val db = FirebaseFirestore.getInstance(dbId)
                                AdminViewModel(StoreRepository(db), ownerUid)
                            }
                        }
                    )
                    AdminDashboardScreen(
                        adminViewModel = adminViewModel,
                        ownerEmail = user.email.orEmpty(),
                        onBackToStore = { currentScreen = AppScreen.Storefront },
                        onSignedOut = { currentScreen = AppScreen.Storefront }
                    )
                }
            } else {
                AdminLoginScreen(
                    currentUser = user,
                    onBack = { currentScreen = AppScreen.Storefront },
                    onOwnerVerified = { /* Reactive authStateFlow switches straight into AdminDashboardScreen */ }
                )
            }
        }
    }
}
