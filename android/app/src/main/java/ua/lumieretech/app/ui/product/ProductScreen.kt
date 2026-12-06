package ua.lumieretech.app.ui.product

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import ua.lumieretech.app.data.local.CartItemEntity
import ua.lumieretech.app.data.remote.ProductDto
import ua.lumieretech.app.data.remote.VariantDto
import ua.lumieretech.app.ui.cart.CartViewModel

@Composable
fun ProductScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProductViewModel = viewModel(),
    cartViewModel: CartViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val cartItems by cartViewModel.items.collectAsStateWithLifecycle()

    Column(modifier = modifier.fillMaxSize()) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
        }

        Box(modifier = Modifier.fillMaxSize()) {
            when (val s = state) {
                is ProductState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))

                is ProductState.Error -> Column(
                    modifier = Modifier.align(Alignment.Center).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(s.message)
                    Button(onClick = viewModel::load) { Text("Повторити") }
                }

                is ProductState.Success -> ProductDetails(
                    product = s.product,
                    fromCache = s.fromCache,
                    cartItems = cartItems,
                    onAddToCart = { variant -> cartViewModel.add(s.product, variant) },
                )
            }
        }
    }
}

/** Обирає варіант, що містить задане значення опції і найбільше збігається з поточним вибором. */
private fun pickVariant(
    variants: List<VariantDto>,
    current: Map<String, String>,
    name: String,
    value: String,
): Map<String, String> {
    val best = variants
        .filter { it.options[name] == value }
        .maxByOrNull { v -> current.count { (k, x) -> k != name && v.options[k] == x } }
    return best?.options ?: current
}

@Composable
private fun ProductDetails(
    product: ProductDto,
    cartItems: List<CartItemEntity>,
    fromCache: Boolean,
    onAddToCart: (VariantDto?) -> Unit,
) {
    val variants = product.variants

    // Вибір користувача: назва опції -> значення (наприклад, «Пам'ять» -> «256 ГБ»).
    var selected by remember(product.id) {
        mutableStateOf(
            (variants.firstOrNull { it.stock > 0 } ?: variants.firstOrNull())?.options ?: emptyMap()
        )
    }
    val variant: VariantDto? = variants.firstOrNull { it.options == selected }
    val optionNames = variants.flatMap { it.options.keys }.distinct()

    val price = variant?.price ?: product.price
    val stock = variant?.stock ?: product.stock
    val inCart = cartItems
        .firstOrNull { it.productId == product.id && it.variantId == (variant?.id ?: 0L) }
        ?.quantity ?: 0
    val canAdd = stock > 0 && inCart < stock && (variants.isEmpty() || variant != null)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AsyncImage(
            model = product.imageUrl,
            contentDescription = product.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clip(RoundedCornerShape(16.dp)),
        )

        Text(product.name, style = MaterialTheme.typography.headlineSmall)
        Text(product.categoryName, style = MaterialTheme.typography.bodyMedium)

        optionNames.forEach { name ->
            Text(name, style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                variants.mapNotNull { it.options[name] }.distinct().forEach { value ->
                    FilterChip(
                        selected = selected[name] == value,
                        onClick = { selected = pickVariant(variants, selected, name, value) },
                        label = { Text(value) },
                    )
                }
            }
        }

        Text("%.2f ₴".format(price), style = MaterialTheme.typography.titleLarge)
        Text(
            if (stock > 0) "В наявності: $stock шт." else "Немає в наявності",
            style = MaterialTheme.typography.bodyMedium,
        )
        if (fromCache) {
            Text(
                "Немає зʼєднання: показано збережену копію, залишок може бути неточним",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }

        Button(
            onClick = { onAddToCart(variant) },
            enabled = canAdd,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Додати в кошик")
        }
        if (inCart > 0) {
            Text(
                if (inCart >= stock) "У кошику: $inCart шт. (максимум на складі)"
                else "У кошику: $inCart шт.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        HorizontalDivider()
        Text("Опис", style = MaterialTheme.typography.titleMedium)
        Text(product.description, style = MaterialTheme.typography.bodyMedium)

        val allSpecs = LinkedHashMap<String, String>().apply {
            putAll(selected)
            val base = LinkedHashMap(product.specs)
            variant?.let { base.putAll(it.specs) }
            base.forEach { (k, v) -> if (k !in selected) put(k, v) }
        }
        if (allSpecs.isNotEmpty()) {
            HorizontalDivider()
            Text("Характеристики", style = MaterialTheme.typography.titleMedium)
            allSpecs.forEach { (name, value) ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    Text(value, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}