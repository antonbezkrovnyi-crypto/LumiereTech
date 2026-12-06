package ua.lumieretech.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.serialization.Serializable
import ua.lumieretech.app.LumiereApp
import ua.lumieretech.app.ui.auth.AuthScreen
import ua.lumieretech.app.ui.cart.CartScreen
import ua.lumieretech.app.ui.catalog.CatalogScreen
import ua.lumieretech.app.ui.checkout.CheckoutScreen
import ua.lumieretech.app.ui.orders.OrdersScreen
import ua.lumieretech.app.ui.product.ProductScreen
import ua.lumieretech.app.ui.settings.SettingsScreen

@Serializable
object CatalogRoute

@Serializable
data class ProductRoute(val id: Long)

@Serializable
object CartRoute

@Serializable
object AuthRoute

@Serializable
object CheckoutRoute

@Serializable
object OrdersRoute

@Serializable
object SettingsRoute

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val app = LocalContext.current.applicationContext as LumiereApp
    val user by app.session.user.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = CatalogRoute,
        modifier = modifier,
    ) {
        composable<CatalogRoute> {
            CatalogScreen(
                onProductClick = { id -> navController.navigate(ProductRoute(id)) },
                onCartClick = { navController.navigate(CartRoute) },
                onAccountClick = { navController.navigate(AuthRoute) },
            )
        }
        composable<ProductRoute> {
            ProductScreen(onBack = { navController.popBackStack() })
        }
        composable<CartRoute> {
            CartScreen(
                onBack = { navController.popBackStack() },
                onCheckout = {
                    if (user == null) {
                        navController.navigate(AuthRoute)
                    } else {
                        navController.navigate(CheckoutRoute)
                    }
                },
            )
        }
        composable<AuthRoute> {
            AuthScreen(
                onBack = { navController.popBackStack() },
                onOrdersClick = { navController.navigate(OrdersRoute) },
                onSettingsClick = { navController.navigate(SettingsRoute) },
            )
        }
        composable<CheckoutRoute> {
            CheckoutScreen(
                onBack = { navController.popBackStack() },
                onDone = {
                    navController.navigate(OrdersRoute) {
                        popUpTo<CatalogRoute>()
                    }
                },
            )
        }
        composable<OrdersRoute> {
            OrdersScreen(onBack = { navController.popBackStack() })
        }
        composable<SettingsRoute> {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
    }
}