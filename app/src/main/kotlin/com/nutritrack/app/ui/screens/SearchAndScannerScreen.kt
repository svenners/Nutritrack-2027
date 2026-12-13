package com.nutritrack.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.ui.platform.LocalContext
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.nutritrack.app.data.NutritionLabelOcrParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.FlipCameraIos
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalUriHandler
import com.nutritrack.app.data.UsdaHealthStatus
import com.nutritrack.app.data.UsdaStatus
import com.nutritrack.app.data.Recipe
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.TextButton
import com.nutritrack.app.ui.components.AddFoodPhotoDialog
import com.nutritrack.app.ui.components.CameraScannerView
import com.nutritrack.app.ui.components.RemoteFoodImage
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nutritrack.app.data.FoodItem
import com.nutritrack.app.data.convertCalValue
import com.nutritrack.app.data.convertMacroValue
import com.nutritrack.app.data.MealSlot
import com.nutritrack.app.data.Micronutrients
import com.nutritrack.app.data.PublicFoodDataSource
import com.nutritrack.app.ui.theme.CarbsPillBg
import com.nutritrack.app.ui.theme.CarbsPillText
import com.nutritrack.app.ui.theme.FatPillBg
import com.nutritrack.app.ui.theme.FatPillText
import com.nutritrack.app.ui.theme.PrimaryFixedMint
import com.nutritrack.app.ui.theme.ProteinPillBg
import com.nutritrack.app.ui.theme.ProteinPillText
import com.nutritrack.app.ui.theme.SecondaryAmber
import com.nutritrack.app.ui.theme.SecondaryFixedPeach
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class SearchTabMode {
    TEXT,
    BARCODE,
    OCR_LABEL
}

@Composable
fun SearchAndScannerScreen(
    initialScannerMode: Boolean = false,
    initialSlot: MealSlot? = null,
    recentFoods: List<FoodItem> = emptyList(),
    favoriteFoods: List<FoodItem> = emptyList(),
    customFoods: List<FoodItem> = emptyList(),
    recipes: List<Recipe> = emptyList(),
    onCreateCustomFood: (FoodItem) -> Unit = {},
    onDeleteCustomFood: (String) -> Unit = {},
    onToggleFavorite: (FoodItem) -> Unit = {},
    onSaveFavorite: (FoodItem) -> Unit = {},
    onLogFood: (FoodItem, MealSlot, Double) -> Unit,
    onLogRecipePortion: ((Recipe, Double, MealSlot) -> Unit)? = null,
    onAddFoodToShoppingList: (FoodItem) -> Unit,
    onUpdateFoodPhoto: (String, String) -> Unit = { _, _ -> }
) {
    var mode by remember(initialScannerMode) {
        mutableStateOf(if (initialScannerMode) SearchTabMode.BARCODE else SearchTabMode.TEXT)
    }
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf("All") }
    var torchOn by remember { mutableStateOf(false) }
    var isSearchingRemote by remember { mutableStateOf(false) }
    var searchResults by remember {
        mutableStateOf((recentFoods + customFoods + favoriteFoods + PublicFoodDataSource.verifiedCatalog).distinctBy { it.id })
    }
    var scannedFood by remember { mutableStateOf<FoodItem?>(null) }
    var customBarcodeInput by remember { mutableStateOf("") }
    var selectedFoodForModal by remember { mutableStateOf<FoodItem?>(null) }
    var currentTargetSlot by remember(initialSlot) { mutableStateOf<MealSlot?>(initialSlot) }
    var photoEditFood by remember { mutableStateOf<FoodItem?>(null) }
    var toastMessage by remember { mutableStateOf<String?>(null) }

    var showCreateCustomDialog by remember { mutableStateOf(false) }
    var customFoodInitialName by remember { mutableStateOf("") }
    var customFoodInitialBarcode by remember { mutableStateOf<String?>(null) }
    var showUsdaDialog by remember { mutableStateOf(false) }

    val usdaStatus by PublicFoodDataSource.usdaStatus.collectAsState()

    val favoriteIds = remember(favoriteFoods) { favoriteFoods.map { it.id }.toSet() }
    val coroutineScope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current

    val performSearch: () -> Unit = {
        keyboardController?.hide()
        val q = searchQuery.trim()
        if (activeFilter == "Favourites" && q.isNotEmpty() && favoriteFoods.none { it.name.contains(q, ignoreCase = true) }) {
            activeFilter = "All"
        }
        coroutineScope.launch {
            val filterParam = when {
                activeFilter == "Recent" || activeFilter == "Favourites" || activeFilter == "Custom" -> "All"
                activeFilter.startsWith("Brazil") -> "Brazil / Zona Sul"
                activeFilter.startsWith("Meat") -> "Meat & Fish"
                activeFilter.startsWith("Raw") -> "Raw & Whole Foods"
                activeFilter.startsWith("Fast Food") -> "Fast Food"
                activeFilter.startsWith("Produce") -> "Produce"
                else -> activeFilter
            }
            val matchesFilterItem: (FoodItem) -> Boolean = { item ->
                when {
                    filterParam == "Brazil / Zona Sul" -> item.category.contains("Brazil", ignoreCase = true) ||
                        item.category.contains("Zona Sul", ignoreCase = true) ||
                        item.brandOrSource.contains("Zona Sul", ignoreCase = true) ||
                        item.brandOrSource.contains("TACO", ignoreCase = true) ||
                        item.brandOrSource.contains("TBCA", ignoreCase = true) ||
                        (item.barcode?.startsWith("789") == true) ||
                        (item.barcode?.startsWith("790") == true)
                    filterParam == "Meat & Fish" -> item.category.contains("Meat", ignoreCase = true) ||
                        item.category.contains("Fish", ignoreCase = true) ||
                        item.category.contains("Seafood", ignoreCase = true) ||
                        item.name.contains("Steak", ignoreCase = true) ||
                        item.name.contains("Salmon", ignoreCase = true) ||
                        item.name.contains("Chicken", ignoreCase = true)
                    filterParam == "Raw & Whole Foods" -> item.name.contains("(Raw", ignoreCase = true) ||
                        item.category.equals("Produce", ignoreCase = true) ||
                        item.category.contains("Meat", ignoreCase = true) ||
                        item.category.contains("Fish", ignoreCase = true) ||
                        item.brandOrSource.contains("Produce", ignoreCase = true)
                    filterParam == "Fast Food" -> item.category.contains("Fast Food", ignoreCase = true) ||
                        item.brandOrSource.contains("McDonald", ignoreCase = true) ||
                        item.brandOrSource.contains("Burger King", ignoreCase = true) ||
                        item.brandOrSource.contains("KFC", ignoreCase = true)
                    filterParam == "Produce" -> item.category.equals("Produce", ignoreCase = true) ||
                        item.brandOrSource.contains("Produce", ignoreCase = true)
                    filterParam == "Breakfast" -> item.category.equals("Breakfast", ignoreCase = true)
                    filterParam.contains(">20g") -> item.proteinGrams >= 20.0
                    filterParam.contains("USDA") -> item.brandOrSource.contains("USDA", ignoreCase = true)
                    else -> true
                }
            }
            val localMatches = PublicFoodDataSource.searchLocalCatalog(q, filterParam)
            val recentMatches = recentFoods.filter {
                (q.isEmpty() ||
                    it.name.contains(q, ignoreCase = true) ||
                    it.brandOrSource.contains(q, ignoreCase = true) ||
                    (it.barcode?.contains(q, ignoreCase = true) == true)) &&
                    matchesFilterItem(it)
            }
            val favMatches = favoriteFoods.filter {
                (q.isEmpty() ||
                    it.name.contains(q, ignoreCase = true) ||
                    it.brandOrSource.contains(q, ignoreCase = true) ||
                    (it.barcode?.contains(q, ignoreCase = true) == true)) &&
                    matchesFilterItem(it)
            }
            val customMatches = customFoods.filter {
                (q.isEmpty() ||
                    it.name.contains(q, ignoreCase = true) ||
                    it.brandOrSource.contains(q, ignoreCase = true) ||
                    (it.barcode?.contains(q, ignoreCase = true) == true)) &&
                    matchesFilterItem(it)
            }
            if (activeFilter == "Custom") {
                searchResults = customMatches
            } else if (activeFilter == "Recent") {
                searchResults = recentMatches
            } else if (q.isNotEmpty()) {
                val initialList = (recentMatches + customMatches + favMatches + localMatches).distinctBy { it.id }
                searchResults = PublicFoodDataSource.rankFoods(initialList, q)
                isSearchingRemote = true
                val combined = PublicFoodDataSource.searchPublicDatabases(q, filterParam)
                val fullList = (recentMatches + customMatches + favMatches + combined).distinctBy { it.id }
                searchResults = PublicFoodDataSource.rankFoods(fullList, q)
                isSearchingRemote = false
            } else {
                searchResults = (recentMatches + customMatches + favMatches + localMatches).distinctBy { it.id }
            }
        }
    }

    LaunchedEffect(searchQuery, activeFilter, recentFoods, favoriteFoods, customFoods) {
        val q = searchQuery.trim()
        if (activeFilter == "Favourites") {
            isSearchingRemote = false
            searchResults = if (q.isEmpty()) {
                favoriteFoods
            } else {
                favoriteFoods.filter {
                    it.name.contains(q, ignoreCase = true) ||
                        it.brandOrSource.contains(q, ignoreCase = true) ||
                        (it.barcode?.contains(q, ignoreCase = true) == true)
                }
            }
        } else if (activeFilter == "Custom") {
            isSearchingRemote = false
            searchResults = if (q.isEmpty()) {
                customFoods
            } else {
                customFoods.filter {
                    it.name.contains(q, ignoreCase = true) ||
                        it.brandOrSource.contains(q, ignoreCase = true) ||
                        (it.barcode?.contains(q, ignoreCase = true) == true)
                }
            }
        } else if (activeFilter == "Recent") {
            isSearchingRemote = false
            searchResults = if (q.isEmpty()) {
                recentFoods
            } else {
                recentFoods.filter {
                    it.name.contains(q, ignoreCase = true) ||
                        it.brandOrSource.contains(q, ignoreCase = true) ||
                        (it.barcode?.contains(q, ignoreCase = true) == true)
                }
            }
        } else {
            val filterParam = when {
                activeFilter.startsWith("Brazil") -> "Brazil / Zona Sul"
                activeFilter.startsWith("Meat") -> "Meat & Fish"
                activeFilter.startsWith("Raw") -> "Raw & Whole Foods"
                activeFilter.startsWith("Fast Food") -> "Fast Food"
                activeFilter.startsWith("Produce") -> "Produce"
                activeFilter.startsWith("Recipes") -> "Recipes"
                else -> activeFilter
            }
            val matchesFilterItem: (FoodItem) -> Boolean = { item ->
                when {
                    filterParam == "Recipes" -> item.id.startsWith("recipe_") || item.category.equals("Recipes", ignoreCase = true)
                    filterParam == "Brazil / Zona Sul" -> item.category.contains("Brazil", ignoreCase = true) ||
                        item.category.contains("Zona Sul", ignoreCase = true) ||
                        item.brandOrSource.contains("Zona Sul", ignoreCase = true) ||
                        item.brandOrSource.contains("TACO", ignoreCase = true) ||
                        item.brandOrSource.contains("TBCA", ignoreCase = true) ||
                        (item.barcode?.startsWith("789") == true) ||
                        (item.barcode?.startsWith("790") == true)
                    filterParam == "Meat & Fish" -> item.category.contains("Meat", ignoreCase = true) ||
                        item.category.contains("Fish", ignoreCase = true) ||
                        item.category.contains("Seafood", ignoreCase = true) ||
                        item.name.contains("Steak", ignoreCase = true) ||
                        item.name.contains("Salmon", ignoreCase = true) ||
                        item.name.contains("Chicken", ignoreCase = true)
                    filterParam == "Raw & Whole Foods" -> item.name.contains("(Raw", ignoreCase = true) ||
                        item.category.equals("Produce", ignoreCase = true) ||
                        item.category.contains("Meat", ignoreCase = true) ||
                        item.category.contains("Fish", ignoreCase = true) ||
                        item.brandOrSource.contains("Produce", ignoreCase = true)
                    filterParam == "Fast Food" -> item.category.contains("Fast Food", ignoreCase = true) ||
                        item.brandOrSource.contains("McDonald", ignoreCase = true) ||
                        item.brandOrSource.contains("Burger King", ignoreCase = true) ||
                        item.brandOrSource.contains("KFC", ignoreCase = true)
                    filterParam == "Produce" -> item.category.equals("Produce", ignoreCase = true) ||
                        item.brandOrSource.contains("Produce", ignoreCase = true)
                    filterParam == "Breakfast" -> item.category.equals("Breakfast", ignoreCase = true)
                    filterParam.contains(">20g") -> item.proteinGrams >= 20.0
                    filterParam.contains("USDA") -> item.brandOrSource.contains("USDA", ignoreCase = true)
                    else -> true
                }
            }
            val recipeFoods = recipes.map { it.toFoodItem() }
            val recipeMatches = if (filterParam == "Brazil / Zona Sul" || filterParam == "Fast Food" || filterParam == "Produce" || filterParam == "Meat & Fish" || filterParam == "Raw & Whole Foods") {
                emptyList()
            } else {
                (if (q.isEmpty()) recipeFoods else recipeFoods.filter {
                    it.name.contains(q, ignoreCase = true) ||
                        it.brandOrSource.contains(q, ignoreCase = true)
                }).filter(matchesFilterItem)
            }

            if (filterParam == "Recipes") {
                searchResults = recipeMatches
            } else {
                val localMatches = PublicFoodDataSource.searchLocalCatalog(q, filterParam)
                val recentMatches = (if (q.isEmpty()) recentFoods else recentFoods.filter {
                    it.name.contains(q, ignoreCase = true) ||
                        it.brandOrSource.contains(q, ignoreCase = true) ||
                        (it.barcode?.contains(q, ignoreCase = true) == true)
                }).filter(matchesFilterItem)

                val favMatches = (if (q.isEmpty()) favoriteFoods else favoriteFoods.filter {
                    it.name.contains(q, ignoreCase = true) ||
                        it.brandOrSource.contains(q, ignoreCase = true) ||
                        (it.barcode?.contains(q, ignoreCase = true) == true)
                }).filter(matchesFilterItem)

                val customMatches = (if (q.isEmpty()) customFoods else customFoods.filter {
                    it.name.contains(q, ignoreCase = true) ||
                        it.brandOrSource.contains(q, ignoreCase = true) ||
                        (it.barcode?.contains(q, ignoreCase = true) == true)
                }).filter(matchesFilterItem)

                val initialList = (recentMatches + recipeMatches + customMatches + favMatches + localMatches).distinctBy { it.id }
                searchResults = if (q.isNotEmpty()) PublicFoodDataSource.rankFoods(initialList, q) else initialList
                if (q.length >= 2) {
                    delay(280)
                    isSearchingRemote = true
                    val combined = PublicFoodDataSource.searchPublicDatabases(q, filterParam)
                    val fullList = (recentMatches + recipeMatches + customMatches + favMatches + combined).distinctBy { it.id }
                    searchResults = PublicFoodDataSource.rankFoods(fullList, q)
                    isSearchingRemote = false
                }
            }
        }
    }

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2200)
            toastMessage = null
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 1. Segmented Tab Control (Text | Barcode | Nutrition Label)
            item {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SegmentedModeButton(
                            modifier = Modifier.weight(1f),
                            selected = mode == SearchTabMode.TEXT,
                            icon = Icons.Default.Search,
                            label = "Text",
                            onClick = { mode = SearchTabMode.TEXT }
                        )
                        SegmentedModeButton(
                            modifier = Modifier.weight(1f),
                            selected = mode == SearchTabMode.BARCODE,
                            icon = Icons.Default.QrCodeScanner,
                            label = "Barcode",
                            onClick = { mode = SearchTabMode.BARCODE }
                        )
                        SegmentedModeButton(
                            modifier = Modifier.weight(1f),
                            selected = mode == SearchTabMode.OCR_LABEL,
                            icon = Icons.Default.DocumentScanner,
                            label = "Nutrition Label",
                            onClick = { mode = SearchTabMode.OCR_LABEL }
                        )
                    }
                }
            }

            // 2. Smart Input Bar with explicit Search button
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.weight(1f),
                        placeholder = {
                            Text(
                                text = "Search foods, brands, barcodes...",
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = MaterialTheme.colorScheme.outline
                            )
                        },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (isSearchingRemote) {
                                    CircularProgressIndicator(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .padding(end = 4.dp),
                                        strokeWidth = 2.dp
                                    )
                                }
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = {
                                        searchQuery = ""
                                        performSearch()
                                    }) {
                                        Icon(
                                            imageVector = Icons.Default.Cancel,
                                            contentDescription = "Clear search",
                                            tint = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            imeAction = ImeAction.Search
                        ),
                        keyboardActions = KeyboardActions(
                            onSearch = { performSearch() }
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color.Transparent
                        )
                    )

                    Button(
                        onClick = { performSearch() },
                        modifier = Modifier.height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Search",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 3. Active Open Database Banner
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Open Food Facts (Global + BR) & USDA",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                    ) {
                                        Text(
                                            text = "Live Sync",
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Text(
                                    text = "Connected to over 3.2M verified public items",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = when (usdaStatus.status) {
                                            UsdaHealthStatus.ONLINE -> PrimaryFixedMint.copy(alpha = 0.15f)
                                            UsdaHealthStatus.RATE_LIMITED -> SecondaryAmber.copy(alpha = 0.20f)
                                            UsdaHealthStatus.UNAUTHORIZED, UsdaHealthStatus.ERROR -> MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                                            UsdaHealthStatus.IDLE -> MaterialTheme.colorScheme.surfaceContainerHighest
                                        },
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .clickable { showUsdaDialog = true }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .background(
                                                        color = when (usdaStatus.status) {
                                                            UsdaHealthStatus.ONLINE -> PrimaryFixedMint
                                                            UsdaHealthStatus.RATE_LIMITED -> SecondaryAmber
                                                            UsdaHealthStatus.UNAUTHORIZED, UsdaHealthStatus.ERROR -> MaterialTheme.colorScheme.error
                                                            UsdaHealthStatus.IDLE -> MaterialTheme.colorScheme.outline
                                                        },
                                                        shape = CircleShape
                                                    )
                                            )
                                            Text(
                                                text = when (usdaStatus.status) {
                                                    UsdaHealthStatus.ONLINE -> "USDA: Online (${usdaStatus.lastResultCount} items)"
                                                    UsdaHealthStatus.RATE_LIMITED -> "USDA: 429 Rate Limited"
                                                    UsdaHealthStatus.UNAUTHORIZED -> "USDA: 403 Key Invalid"
                                                    UsdaHealthStatus.ERROR -> "USDA: Offline"
                                                    UsdaHealthStatus.IDLE -> "USDA: Ready"
                                                },
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = when (usdaStatus.status) {
                                                    UsdaHealthStatus.ONLINE -> MaterialTheme.colorScheme.primary
                                                    UsdaHealthStatus.RATE_LIMITED -> SecondaryAmber
                                                    UsdaHealthStatus.UNAUTHORIZED, UsdaHealthStatus.ERROR -> MaterialTheme.colorScheme.error
                                                    UsdaHealthStatus.IDLE -> MaterialTheme.colorScheme.onSurfaceVariant
                                                }
                                            )
                                            Icon(
                                                imageVector = Icons.Default.Tune,
                                                contentDescription = "Configure USDA Key",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(11.dp)
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHighest
                                    ) {
                                        Text(
                                            text = "Raw Catalog: 90+ Offline",
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        Icon(
                            imageVector = Icons.Default.Dns,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // 4. Collapsible Barcode / Nutrition Label OCR Scanner Viewport
            item {
                AnimatedVisibility(visible = mode != SearchTabMode.TEXT) {
                    ScannerViewportSection(
                        mode = mode,
                        torchOn = torchOn,
                        onToggleTorch = { torchOn = !torchOn },
                        scannedFood = scannedFood,
                        barcodeInput = customBarcodeInput,
                        onBarcodeInputChange = { customBarcodeInput = it },
                        onScanBarcode = { code ->
                            val clean = code.trim()
                            customBarcodeInput = clean
                            coroutineScope.launch {
                                val savedHit = (customFoods + favoriteFoods).firstOrNull {
                                    it.barcode?.trim() == clean
                                }
                                if (savedHit != null) {
                                    scannedFood = savedHit
                                    toastMessage = "Scanned ${savedHit.name} (${savedHit.barcode ?: clean})"
                                } else {
                                    isSearchingRemote = true
                                    val hit = PublicFoodDataSource.lookupByBarcode(clean)
                                    isSearchingRemote = false
                                    if (hit != null) {
                                        scannedFood = hit
                                        toastMessage = "Scanned ${hit.name} (${hit.barcode ?: clean})"
                                    } else {
                                        val unrecognizedItem = FoodItem(
                                            id = "custom_barcode_${clean}_${System.currentTimeMillis()}",
                                            name = "Product ($clean)",
                                            calories = 0,
                                            proteinGrams = 0.0,
                                            carbsGrams = 0.0,
                                            fatGrams = 0.0,
                                            servingDescription = "1 serving",
                                            category = "Scanned Item",
                                            barcode = clean,
                                            brandOrSource = "Scanned Barcode",
                                            isVerified = false
                                        )
                                        scannedFood = unrecognizedItem
                                        toastMessage = "Barcode $clean not in Open Food Facts — tap Review & Log or Scan Label to save it."
                                    }
                                }
                            }
                        },
                        onNutritionLabelScanned = { detectedFood ->
                            scannedFood = detectedFood
                            selectedFoodForModal = detectedFood
                            toastMessage = "Label recognized: ${detectedFood.name} (${detectedFood.calories} kcal)"
                        },
                        onReviewAndLog = {
                            selectedFoodForModal = scannedFood
                        },
                        onClearScannedFood = {
                            scannedFood = null
                        }
                    )
                }
            }

            // 5. Quick Filter Pills
            item {
                val filters = listOf(
                    "All",
                    "Brazil / Zona Sul 🇧🇷",
                    "Meat & Fish 🥩",
                    "Raw & Whole Foods 🥑",
                    "Produce 🥦",
                    "Fast Food 🍔",
                    "Recipes 🍲",
                    "Favourites",
                    "Custom",
                    "Recent",
                    "Breakfast",
                    "High Protein (>20g)",
                    "USDA Certified"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filters.forEach { filter ->
                        val isSelected = activeFilter == filter
                        Surface(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { activeFilter = filter },
                            shape = CircleShape,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (filter == "All") {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = null,
                                        tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(15.dp)
                                    )
                                } else if (filter.startsWith("Meat & Fish")) {
                                    Icon(
                                        imageVector = Icons.Default.Restaurant,
                                        contentDescription = null,
                                        tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else SecondaryAmber,
                                        modifier = Modifier.size(15.dp)
                                    )
                                } else if (filter.startsWith("Raw & Whole")) {
                                    Icon(
                                        imageVector = Icons.Default.Eco,
                                        contentDescription = null,
                                        tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else PrimaryFixedMint,
                                        modifier = Modifier.size(15.dp)
                                    )
                                } else if (filter.startsWith("Fast Food")) {
                                    Icon(
                                        imageVector = Icons.Default.Fastfood,
                                        contentDescription = null,
                                        tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else SecondaryAmber,
                                        modifier = Modifier.size(15.dp)
                                    )
                                } else if (filter.startsWith("Produce")) {
                                    Icon(
                                        imageVector = Icons.Default.Eco,
                                        contentDescription = null,
                                        tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else PrimaryFixedMint,
                                        modifier = Modifier.size(15.dp)
                                    )
                                } else if (filter.startsWith("Recipes")) {
                                    Icon(
                                        imageVector = Icons.Default.RestaurantMenu,
                                        contentDescription = null,
                                        tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                } else if (filter == "Favourites") {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else SecondaryAmber,
                                        modifier = Modifier.size(15.dp)
                                    )
                                } else if (filter == "Custom") {
                                    Icon(
                                        imageVector = Icons.Default.Restaurant,
                                        contentDescription = null,
                                        tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                } else if (filter == "Recent") {
                                    Icon(
                                        imageVector = Icons.Default.History,
                                        contentDescription = null,
                                        tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                Text(
                                    text = when {
                                        filter == "Favourites" -> "Favourites (${favoriteFoods.size})"
                                        filter == "Custom" -> "Custom (${customFoods.size})"
                                        filter.startsWith("Recipes") -> "Recipes (${recipes.size})"
                                        else -> filter
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // 6. Verified Results Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when {
                            activeFilter == "Favourites" -> "Stored Favourite Items"
                            activeFilter == "Custom" -> "Custom Created Foods"
                            activeFilter.startsWith("Recipes") -> "Custom Recipes & Meal Preps"
                            else -> "Food Results"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    customFoodInitialName = searchQuery.trim()
                                    customFoodInitialBarcode = null
                                    showCreateCustomDialog = true
                                },
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Custom Food",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        Text(
                            text = "${searchResults.size} items",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Empty state if no results found
            if (searchResults.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = if (activeFilter == "Custom") "No Custom Foods Yet" else "No matching foods found",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (activeFilter == "Custom") {
                                    "Tap 'Create Custom Food' to save dishes, meals, or ingredients with your own macros."
                                } else if (searchQuery.isNotBlank()) {
                                    "Can't find '$searchQuery'? Create a custom food item with your own macros and save it to your catalog."
                                } else {
                                    "Try adjusting your search terms or filter, or create a custom food item."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = {
                                    customFoodInitialName = searchQuery.trim()
                                    customFoodInitialBarcode = null
                                    showCreateCustomDialog = true
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    if (searchQuery.isNotBlank()) "Create '$searchQuery' Custom Food" else "Create Custom Food"
                                )
                            }
                        }
                    }
                }
            }

            // 7. Verified Food Results List
            items(searchResults, key = { it.id }) { food ->
                val isFav = food.id in favoriteIds
                FoodResultCard(
                    food = food,
                    isFavorite = isFav,
                    onToggleFavorite = {
                        onToggleFavorite(food)
                        toastMessage = if (isFav) {
                            "Removed ${food.name} from Favourites"
                        } else {
                            "Saved ${food.name} to Favourites!"
                        }
                    },
                    onEditPhoto = { photoEditFood = food },
                    onClickCard = { selectedFoodForModal = food },
                    onQuickAdd = { selectedFoodForModal = food }
                )
            }

            // 8. Educational Trust Micro-Banner
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.DocumentScanner,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Instant Nutrition Label OCR & Barcode Lookup",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Connected to Open Food Facts & USDA FoodData Central to extract full macro and micronutrient breakdowns into your diary or recipes.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Toast Confirmation Banner
        toastMessage?.let { msg ->
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.inverseSurface,
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = PrimaryFixedMint,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = msg,
                        color = MaterialTheme.colorScheme.inverseOnSurface,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }

    if (showCreateCustomDialog) {
        CreateCustomFoodDialog(
            initialName = customFoodInitialName,
            initialBarcode = customFoodInitialBarcode,
            onDismiss = { showCreateCustomDialog = false },
            onSaveCustomFood = { newFood ->
                onCreateCustomFood(newFood)
                showCreateCustomDialog = false
                toastMessage = "Created '${newFood.name}' and added to catalog!"
                activeFilter = "Custom"
                searchQuery = ""
                selectedFoodForModal = newFood
            }
        )
    }

    selectedFoodForModal?.let { item ->
        val matchedRecipe = recipes.find { "recipe_${it.id}" == item.id || it.id == item.id }
        if (matchedRecipe != null) {
            PortionRecipeDialog(
                recipe = matchedRecipe,
                initialSlot = currentTargetSlot,
                onDismiss = { selectedFoodForModal = null },
                onConfirmPortion = { portions, slot ->
                    currentTargetSlot = slot
                    if (onLogRecipePortion != null) {
                        onLogRecipePortion(matchedRecipe, portions, slot)
                    } else {
                        onLogFood(matchedRecipe.toFoodItem(), slot, portions)
                    }
                    selectedFoodForModal = null
                    val roundedP = (portions * 100).roundToInt() / 100.0
                    toastMessage = "Logged ${roundedP}x portion of ${matchedRecipe.name} to ${slot.displayName}!"
                }
            )
        } else {
            val isFav = item.id in favoriteIds
            FoodDetailAndLogDialog(
                food = item,
                isFavorite = isFav,
                initialSlot = currentTargetSlot,
                onToggleFavorite = {
                    onToggleFavorite(item)
                    toastMessage = if (isFav) {
                        "Removed ${item.name} from Favourites"
                    } else {
                        "Saved ${item.name} to Favourites!"
                    }
                },
                onSaveFavoriteFood = { favFood ->
                    onSaveFavorite(favFood)
                    toastMessage = if (isFav) {
                        "Updated ${favFood.name} in Favourites!"
                    } else {
                        "Saved ${favFood.name} to Favourites!"
                    }
                },
                onEditPhoto = { photoEditFood = item },
                onDismiss = { selectedFoodForModal = null },
                onConfirmLog = { slot, portions ->
                    currentTargetSlot = slot
                    onLogFood(item, slot, portions)
                    selectedFoodForModal = null
                    val totalGrams = (item.servingWeightGrams * portions).roundToInt()
                    val roundedP = (portions * 100).roundToInt() / 100.0
                    toastMessage = "Logged ${totalGrams}g (${roundedP}x) to ${slot.displayName}!"
                },
                onConfirmLogFood = { loggedItem, slot, portions ->
                    currentTargetSlot = slot
                    onLogFood(loggedItem, slot, portions)
                    selectedFoodForModal = null
                    toastMessage = "Logged ${loggedItem.name} (${portions}x) to ${slot.displayName}!"
                },
                onAddToShopping = {
                    onAddFoodToShoppingList(item)
                    selectedFoodForModal = null
                    toastMessage = "Added ${item.name} to Shopping List!"
                }
            )
        }
    }

    photoEditFood?.let { food ->
        AddFoodPhotoDialog(
            food = food,
            onDismiss = { photoEditFood = null },
            onSavePhotoUrl = { newUrl ->
                onUpdateFoodPhoto(food.id, newUrl)
                photoEditFood = null
                toastMessage = "Saved photo for ${food.name}!"
            }
        )
    }

    if (showUsdaDialog) {
        UsdaStatusAndKeyDialog(
            usdaStatus = usdaStatus,
            onDismiss = { showUsdaDialog = false },
            onTestConnection = { key ->
                coroutineScope.launch {
                    val res = PublicFoodDataSource.testUsdaConnection(key)
                    toastMessage = res.message
                }
            },
            onSaveKey = { newKey ->
                PublicFoodDataSource.customApiKey = newKey.trim().ifBlank { null }
                coroutineScope.launch {
                    val res = PublicFoodDataSource.testUsdaConnection(newKey)
                    toastMessage = if (res.status == UsdaHealthStatus.ONLINE) {
                        "USDA API Key saved! Connection verified."
                    } else {
                        res.message
                    }
                }
                showUsdaDialog = false
            }
        )
    }
}

@Composable
private fun SegmentedModeButton(
    modifier: Modifier = Modifier,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.surfaceContainerLowest else Color.Transparent,
        shadowElevation = if (selected) 1.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ScannerViewportSection(
    mode: SearchTabMode,
    torchOn: Boolean,
    onToggleTorch: () -> Unit,
    scannedFood: FoodItem?,
    barcodeInput: String,
    onBarcodeInputChange: (String) -> Unit,
    onScanBarcode: (String) -> Unit,
    onNutritionLabelScanned: (FoodItem) -> Unit,
    onReviewAndLog: () -> Unit,
    onClearScannedFood: () -> Unit = {}
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Live CameraX + ML Kit Viewport
        CameraScannerView(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp),
            mode = mode,
            onBarcodeScanned = onScanBarcode,
            onNutritionLabelScanned = onNutritionLabelScanned
        )

        // Prominent Screenshot / Gallery Image Picker for OCR Nutrition Labels
        if (mode == SearchTabMode.OCR_LABEL) {
            val context = LocalContext.current
            val coroutineScope = rememberCoroutineScope()
            var isDecodingImage by remember { mutableStateOf(false) }
            val imagePickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.GetContent()
            ) { uri: Uri? ->
                if (uri != null) {
                    coroutineScope.launch {
                        isDecodingImage = true
                        val bitmap = withContext(Dispatchers.IO) {
                            try {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                                    ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, _, _ ->
                                        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                                        decoder.isMutableRequired = true
                                    }
                                } else {
                                    @Suppress("DEPRECATION")
                                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                                }
                            } catch (_: Exception) {
                                null
                            }
                        }
                        if (bitmap != null) {
                            val inputImage = InputImage.fromBitmap(bitmap, 0)
                            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                            recognizer.process(inputImage)
                                .addOnSuccessListener { visionText ->
                                    val parsed = NutritionLabelOcrParser.parseVisionText(visionText)
                                    val detectedFood = parsed.toFoodItem("Imported Screenshot")
                                    onNutritionLabelScanned(detectedFood)
                                    isDecodingImage = false
                                }
                                .addOnFailureListener {
                                    isDecodingImage = false
                                }
                        } else {
                            isDecodingImage = false
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { imagePickerLauncher.launch("image/*") },
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isDecodingImage) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(
                                    imageVector = Icons.Default.AddPhotoAlternate,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Import Screenshot or Photo",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Continente, Auchan, Pingo Doce, Tesco screenshots & packaging photos",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Manual Barcode Lookup Row (connects to Open Food Facts API v2)
        if (mode == SearchTabMode.BARCODE) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = barcodeInput,
                    onValueChange = onBarcodeInputChange,
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    placeholder = { Text("Enter EAN-13 / UPC barcode...", fontSize = 12.sp) },
                    shape = RoundedCornerShape(12.dp)
                )
                Button(
                    onClick = { onScanBarcode(barcodeInput) },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Lookup")
                }
            }
        }

        // Detected Nutrition Facts Card (shown only after a barcode or nutrition label is scanned)
        if (scannedFood != null) {
            val isUncataloged = scannedFood.calories == 0
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            RemoteFoodImage(
                                url = scannedFood.imageUrl,
                                fallbackText = scannedFood.name,
                                modifier = Modifier.size(40.dp),
                                shape = RoundedCornerShape(10.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (mode == SearchTabMode.OCR_LABEL) {
                                        "Nutrition Facts Detected"
                                    } else if (isUncataloged) {
                                        "Barcode Scanned (New Item)"
                                    } else {
                                        "Barcode Recognized"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isUncataloged) SecondaryAmber else MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = scannedFood.name,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isUncataloged) {
                                        "EAN/UPC: ${scannedFood.barcode ?: ""} • Tap to set details & log"
                                    } else {
                                        "${scannedFood.servingDescription} • ${scannedFood.calories} kcal"
                                    },
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Button(
                                onClick = onReviewAndLog,
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.TaskAlt,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isUncataloged) "Add Details & Log" else "Review & Log", fontSize = 12.sp)
                            }

                            IconButton(
                                onClick = onClearScannedFood,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear scan result",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Macro & Micro Pills Row (only show if not uncataloged)
                    if (!isUncataloged) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MacroColoredPill("${scannedFood.fatGrams.roundToInt()}g Fat", FatPillBg, FatPillText)
                            MacroColoredPill("${scannedFood.carbsGrams.roundToInt()}g Carbs", CarbsPillBg, CarbsPillText)
                            MacroColoredPill("${scannedFood.proteinGrams.roundToInt()}g Protein", ProteinPillBg, ProteinPillText)
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainer
                            ) {
                                Text(
                                    text = "Ca ${(scannedFood.micros.calciumMg / 10).roundToInt()}%",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainer
                            ) {
                                Text(
                                    text = "Fe ${((scannedFood.micros.ironMg / 16.0) * 100).roundToInt()}%",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FoodResultCard(
    food: FoodItem,
    isFavorite: Boolean = false,
    onToggleFavorite: () -> Unit = {},
    onEditPhoto: () -> Unit = {},
    onClickCard: () -> Unit,
    onQuickAdd: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClickCard),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Food Thumbnail with initial fallback
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onEditPhoto)
            ) {
                RemoteFoodImage(
                    url = food.imageUrl,
                    fallbackText = food.name,
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(10.dp)
                )
            }

            // Food Name, Source/Serving, Calories & Macros
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = food.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (food.id.startsWith("recipe_")) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Text(
                                text = "🍲 Recipe",
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    } else if (food.id.startsWith("custom")) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "Custom",
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    } else if (food.isVerified) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Verified",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    food.nutriScore?.let { score ->
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Text(
                                text = "Score $score",
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Text(
                    text = "${food.brandOrSource} • ${food.servingDescription}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${food.calories} kcal",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(text = "•", fontSize = 10.sp, color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = "P ${food.proteinGrams.roundToInt()}g",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ProteinPillText
                    )
                    Text(text = "•", fontSize = 10.sp, color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = "C ${food.carbsGrams.roundToInt()}g",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CarbsPillText
                    )
                    Text(text = "•", fontSize = 10.sp, color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = "F ${food.fatGrams.roundToInt()}g",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = FatPillText
                    )
                }
            }

            // Compact Action Buttons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onEditPhoto),
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = "Edit photo for ${food.name}",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onToggleFavorite),
                    shape = RoundedCornerShape(8.dp),
                    color = if (isFavorite) {
                        SecondaryFixedPeach.copy(alpha = 0.65f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = if (isFavorite) "Remove ${food.name} from favourites" else "Add ${food.name} to favourites",
                            tint = if (isFavorite) SecondaryAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onQuickAdd),
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Quick log ${food.name}",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MacroColoredPill(text: String, bg: Color, fg: Color) {
    val nutriColors = com.nutritrack.app.ui.theme.LocalNutriColors.current
    val (resolvedBg, resolvedFg) = when (bg) {
        FatPillBg -> nutriColors.fatPillBg to nutriColors.fatPillText
        CarbsPillBg -> nutriColors.carbsPillBg to nutriColors.carbsPillText
        ProteinPillBg -> nutriColors.proteinPillBg to nutriColors.proteinPillText
        else -> bg to fg
    }
    Surface(
        shape = CircleShape,
        color = resolvedBg
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = resolvedFg
        )
    }
}

enum class QuantityUnitMode {
    GRAMS,
    PORTIONS
}

@Composable
fun QuantityInputEditor(
    baseServingGrams: Double,
    servingDescription: String,
    portions: Double,
    onPortionsChange: (Double) -> Unit
) {
    val safeBaseGrams = baseServingGrams.coerceAtLeast(1.0)
    val defaultMode = if (baseServingGrams != 100.0) QuantityUnitMode.PORTIONS else QuantityUnitMode.GRAMS
    var unitMode by remember(baseServingGrams) { mutableStateOf(defaultMode) }
    var textValue by remember(unitMode, portions, safeBaseGrams) {
        mutableStateOf(
            if (unitMode == QuantityUnitMode.GRAMS) {
                (safeBaseGrams * portions).roundToInt().toString()
            } else {
                val rounded = (portions * 100).roundToInt() / 100.0
                if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString()
            }
        )
    }

    val currentGrams = (safeBaseGrams * portions).roundToInt()
    val currentPortionsRounded = (portions * 100).roundToInt() / 100.0

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Segmented Unit Switcher: Grams (g) vs Portions (x)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Quantity (Grams or Portions):",
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp
            )
            Text(
                text = "${currentGrams}g = ${currentPortionsRounded}x (${safeBaseGrams.roundToInt()}g/portion)",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .clickable { unitMode = QuantityUnitMode.GRAMS },
                    shape = CircleShape,
                    color = if (unitMode == QuantityUnitMode.GRAMS) {
                        MaterialTheme.colorScheme.surfaceContainerLowest
                    } else {
                        Color.Transparent
                    }
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Grams (g)",
                            fontSize = 12.sp,
                            fontWeight = if (unitMode == QuantityUnitMode.GRAMS) FontWeight.Bold else FontWeight.Medium,
                            color = if (unitMode == QuantityUnitMode.GRAMS) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .clickable { unitMode = QuantityUnitMode.PORTIONS },
                    shape = CircleShape,
                    color = if (unitMode == QuantityUnitMode.PORTIONS) {
                        MaterialTheme.colorScheme.surfaceContainerLowest
                    } else {
                        Color.Transparent
                    }
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Portions (${safeBaseGrams.roundToInt()}g)",
                            fontSize = 12.sp,
                            fontWeight = if (unitMode == QuantityUnitMode.PORTIONS) FontWeight.Bold else FontWeight.Medium,
                            color = if (unitMode == QuantityUnitMode.PORTIONS) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Editable Text Field for Grams or Portions
        OutlinedTextField(
            value = textValue,
            onValueChange = { input ->
                textValue = input
                val parsed = input.toDoubleOrNull()
                if (parsed != null && parsed > 0.0) {
                    val newPortions = if (unitMode == QuantityUnitMode.GRAMS) {
                        parsed / safeBaseGrams
                    } else {
                        parsed
                    }
                    onPortionsChange(newPortions.coerceIn(0.01, 50.0))
                }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = {
                Text(
                    if (unitMode == QuantityUnitMode.GRAMS) {
                        "Enter weight in grams (1 portion = ${safeBaseGrams.roundToInt()}g)"
                    } else {
                        "Enter number of portions (1x = ${safeBaseGrams.roundToInt()}g • $servingDescription)"
                    },
                    fontSize = 11.sp
                )
            },
            suffix = {
                Text(
                    text = if (unitMode == QuantityUnitMode.GRAMS) "g" else "portions",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
            },
            shape = RoundedCornerShape(12.dp)
        )

        // Quick Preset Chips for the active mode
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (unitMode == QuantityUnitMode.GRAMS) {
                listOf(30, 50, 100, 150, 200, 250, 300).forEach { g ->
                    val isSelected = currentGrams == g
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            textValue = g.toString()
                            onPortionsChange(g.toDouble() / safeBaseGrams)
                        },
                        label = { Text("${g}g", fontSize = 11.sp) }
                    )
                }
            } else {
                listOf(0.25, 0.5, 0.75, 1.0, 1.5, 2.0, 3.0).forEach { mult ->
                    val isSelected = kotlin.math.abs(portions - mult) < 0.02
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            textValue = mult.toString()
                            onPortionsChange(mult)
                        },
                        label = { Text("${mult}x", fontSize = 11.sp) }
                    )
                }
            }
        }
    }
}

@Composable
internal fun FoodDetailAndLogDialog(
    food: FoodItem,
    isFavorite: Boolean = false,
    initialSlot: MealSlot? = null,
    initialEditing: Boolean = false,
    onToggleFavorite: () -> Unit = {},
    onSaveFavoriteFood: ((FoodItem) -> Unit)? = null,
    onSaveToOfflineDb: ((FoodItem) -> Unit)? = null,
    onEditPhoto: () -> Unit = {},
    onEditFood: (() -> Unit)? = null,
    onDismiss: () -> Unit,
    onConfirmLog: (MealSlot, Double) -> Unit = { _, _ -> },
    onConfirmLogFood: ((FoodItem, MealSlot, Double) -> Unit)? = null,
    onAddToShopping: () -> Unit
) {
    var customName by remember(food.name) { mutableStateOf(food.name) }
    var customServingDescription by remember(food.servingDescription) {
        mutableStateOf(food.servingDescription)
    }
    var customServingWeightGrams by remember(food.servingWeightGrams) {
        mutableStateOf(
            if (food.servingWeightGrams % 1.0 == 0.0) food.servingWeightGrams.toInt().toString()
            else food.servingWeightGrams.toString()
        )
    }
    var nutritionBasis by remember(food.id) {
        mutableStateOf(food.nutritionBasis)
    }
    var customCalories by remember(food.id) {
        mutableStateOf(if (food.effectiveBaseCalories > 0) food.effectiveBaseCalories.toString() else (if (food.calories > 0) food.calories.toString() else ""))
    }
    var customProtein by remember(food.id) {
        mutableStateOf(if (food.effectiveBaseProtein > 0.0) (if (food.effectiveBaseProtein % 1.0 == 0.0) food.effectiveBaseProtein.toInt().toString() else food.effectiveBaseProtein.toString()) else (if (food.proteinGrams > 0.0) food.proteinGrams.toString() else ""))
    }
    var customCarbs by remember(food.id) {
        mutableStateOf(if (food.effectiveBaseCarbs > 0.0) (if (food.effectiveBaseCarbs % 1.0 == 0.0) food.effectiveBaseCarbs.toInt().toString() else food.effectiveBaseCarbs.toString()) else (if (food.carbsGrams > 0.0) food.carbsGrams.toString() else ""))
    }
    var customFat by remember(food.id) {
        mutableStateOf(if (food.effectiveBaseFat > 0.0) (if (food.effectiveBaseFat % 1.0 == 0.0) food.effectiveBaseFat.toInt().toString() else food.effectiveBaseFat.toString()) else (if (food.fatGrams > 0.0) food.fatGrams.toString() else ""))
    }
    val bm = food.baseMicros ?: food.micros
    var customFiber by remember(food.id) {
        mutableStateOf(if (bm.fiberGrams > 0.0) (if (bm.fiberGrams % 1.0 == 0.0) bm.fiberGrams.toInt().toString() else bm.fiberGrams.toString()) else "")
    }
    var customSodium by remember(food.id) {
        mutableStateOf(if (bm.sodiumMg > 0.0) (if (bm.sodiumMg % 1.0 == 0.0) bm.sodiumMg.toInt().toString() else bm.sodiumMg.toString()) else "")
    }
    var customPotassium by remember(food.id) {
        mutableStateOf(if (bm.potassiumMg > 0.0) (if (bm.potassiumMg % 1.0 == 0.0) bm.potassiumMg.toInt().toString() else bm.potassiumMg.toString()) else "")
    }
    var customCalcium by remember(food.id) {
        mutableStateOf(if (bm.calciumMg > 0.0) (if (bm.calciumMg % 1.0 == 0.0) bm.calciumMg.toInt().toString() else bm.calciumMg.toString()) else "")
    }
    var ironVal = bm.ironMg
    var customIron by remember(food.id) {
        mutableStateOf(if (ironVal > 0.0) (if (ironVal % 1.0 == 0.0) ironVal.toInt().toString() else ironVal.toString()) else "")
    }
    var customVitaminC by remember(food.id) {
        mutableStateOf(if (bm.vitaminCMg > 0.0) (if (bm.vitaminCMg % 1.0 == 0.0) bm.vitaminCMg.toInt().toString() else bm.vitaminCMg.toString()) else "")
    }
    var customVitaminD by remember(food.id) {
        mutableStateOf(if (bm.vitaminDMcg > 0.0) (if (bm.vitaminDMcg % 1.0 == 0.0) bm.vitaminDMcg.toInt().toString() else bm.vitaminDMcg.toString()) else "")
    }
    var isEditingNutrition by remember {
        mutableStateOf(initialEditing || food.calories == 0 || !food.isVerified)
    }
    var showMicrosInDialog by remember {
        mutableStateOf(
            food.micros.fiberGrams > 0.0 || food.micros.sodiumMg > 0.0 || food.micros.potassiumMg > 0.0 ||
            food.micros.calciumMg > 0.0 || food.micros.ironMg > 0.0 || food.micros.vitaminCMg > 0.0 || food.micros.vitaminDMcg > 0.0
        )
    }

    var selectedSlot by remember(food.id, initialSlot) { mutableStateOf<MealSlot?>(initialSlot) }
    var portions by remember { mutableDoubleStateOf(1.0) }

    val effWeight = customServingWeightGrams.toDoubleOrNull()?.coerceAtLeast(1.0) ?: food.servingWeightGrams
    val effDesc = customServingDescription.trim().ifEmpty { food.servingDescription }
    val scaleRatio = if (nutritionBasis == "per_100g") effWeight / 100.0 else 1.0

    val rawP = customProtein.toDoubleOrNull() ?: (food.proteinGrams / scaleRatio)
    val rawC = customCarbs.toDoubleOrNull() ?: (food.carbsGrams / scaleRatio)
    val rawF = customFat.toDoubleOrNull() ?: (food.fatGrams / scaleRatio)
    val pVal = ((rawP * scaleRatio) * 10).roundToInt() / 10.0
    val cVal = ((rawC * scaleRatio) * 10).roundToInt() / 10.0
    val fVal = ((rawF * scaleRatio) * 10).roundToInt() / 10.0
    val calcCals = (pVal * 4 + cVal * 4 + fVal * 9).roundToInt()
    val rawCals = customCalories.toIntOrNull() ?: (if (food.calories > 0) (food.calories / scaleRatio).roundToInt() else calcCals)
    val effectiveCalories = if (rawCals > 0) (rawCals * scaleRatio).roundToInt() else food.calories

    val baseMicrosObj = Micronutrients(
        fiberGrams = customFiber.toDoubleOrNull() ?: 0.0,
        sodiumMg = customSodium.toDoubleOrNull() ?: 0.0,
        potassiumMg = customPotassium.toDoubleOrNull() ?: 0.0,
        calciumMg = customCalcium.toDoubleOrNull() ?: 0.0,
        ironMg = customIron.toDoubleOrNull() ?: 0.0,
        vitaminCMg = customVitaminC.toDoubleOrNull() ?: 0.0,
        vitaminDMcg = customVitaminD.toDoubleOrNull() ?: 0.0
    )

    val effectiveFood = food.copy(
        name = customName.trim().ifEmpty { food.name },
        servingDescription = effDesc,
        servingWeightGrams = effWeight,
        macroReferenceWeightGrams = if (nutritionBasis == "per_100g") 100.0 else effWeight,
        nutritionBasis = nutritionBasis,
        baseCalories = rawCals,
        baseProteinGrams = rawP,
        baseCarbsGrams = rawC,
        baseFatGrams = rawF,
        baseMicros = baseMicrosObj,
        calories = effectiveCalories,
        proteinGrams = pVal,
        carbsGrams = cVal,
        fatGrams = fVal,
        micros = food.micros.copy(
            fiberGrams = (((customFiber.toDoubleOrNull() ?: (food.micros.fiberGrams / scaleRatio))) * scaleRatio * 10).roundToInt() / 10.0,
            sodiumMg = (((customSodium.toDoubleOrNull() ?: (food.micros.sodiumMg / scaleRatio))) * scaleRatio).roundToInt().toDouble(),
            potassiumMg = (((customPotassium.toDoubleOrNull() ?: (food.micros.potassiumMg / scaleRatio))) * scaleRatio).roundToInt().toDouble(),
            calciumMg = (((customCalcium.toDoubleOrNull() ?: (food.micros.calciumMg / scaleRatio))) * scaleRatio).roundToInt().toDouble(),
            ironMg = (((customIron.toDoubleOrNull() ?: (food.micros.ironMg / scaleRatio))) * scaleRatio * 10).roundToInt() / 10.0,
            vitaminCMg = (((customVitaminC.toDoubleOrNull() ?: (food.micros.vitaminCMg / scaleRatio))) * scaleRatio * 10).roundToInt() / 10.0,
            vitaminDMcg = (((customVitaminD.toDoubleOrNull() ?: (food.micros.vitaminDMcg / scaleRatio))) * scaleRatio * 10).roundToInt() / 10.0
        )
    )

    val scaledMicros = effectiveFood.micros.scale(portions)
    val totalGrams = (effectiveFood.servingWeightGrams * portions).roundToInt()
    val roundedPortions = (portions * 100).roundToInt() / 100.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = effectiveFood.name, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${effectiveFood.brandOrSource} ${effectiveFood.barcode?.let { "• EAN: $it" } ?: ""}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (onEditFood != null) {
                        Surface(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = onEditFood),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Food",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Edit",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                if (onSaveFavoriteFood != null) {
                                    onSaveFavoriteFood(effectiveFood)
                                } else {
                                    onToggleFavorite()
                                }
                            },
                        shape = CircleShape,
                        color = if (isFavorite) {
                            SecondaryFixedPeach.copy(alpha = 0.7f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = "Toggle Favourite",
                                tint = if (isFavorite) SecondaryAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isFavorite) "Saved" else "Favourite",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isFavorite) SecondaryAmber else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Editable details for nutrition (Macros & Micros)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val servingWeightLabel = if (effWeight % 1.0 == 0.0) "${effWeight.toInt()}g" else "${effWeight}g"
                        val servingDisplayHeader = if (effDesc.contains(servingWeightLabel, ignoreCase = true) ||
                            effDesc.contains("${effWeight.roundToInt()} g", ignoreCase = true)) {
                            effDesc
                        } else if (effDesc.equals("100g", ignoreCase = true) || effDesc.isBlank()) {
                            servingWeightLabel
                        } else {
                            "$effDesc ($servingWeightLabel)"
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Nutritional Values (per $servingDisplayHeader)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Surface(
                                shape = CircleShape,
                                color = if (isEditingNutrition) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { isEditingNutrition = !isEditingNutrition }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = null,
                                        modifier = Modifier.size(12.dp),
                                        tint = if (isEditingNutrition) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = if (isEditingNutrition) "Done" else "Edit Macros & Micros",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isEditingNutrition) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        if (isEditingNutrition) {
                            OutlinedTextField(
                                value = customName,
                                onValueChange = { customName = it },
                                label = { Text("Product / Food Name", fontSize = 11.sp) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp)
                            )

                            // Serving Size & Weight for the macro nutrients
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = customServingDescription,
                                    onValueChange = { customServingDescription = it },
                                    label = { Text("Serving Size / Unit", fontSize = 11.sp) },
                                    placeholder = { Text("1 scoop, 1 plate, 1 slice") },
                                    modifier = Modifier.weight(1.2f),
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                OutlinedTextField(
                                    value = customServingWeightGrams,
                                    onValueChange = { customServingWeightGrams = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                    label = { Text("Serving Weight (g)", fontSize = 11.sp) },
                                    placeholder = { Text("100") },
                                    modifier = Modifier.weight(0.8f),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }

                            val is100g = nutritionBasis == "per_100g"
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Enter nutrition values for:",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(
                                        selected = is100g,
                                        onClick = {
                                            if (!is100g && effWeight != 100.0) {
                                                val factor = 100.0 / effWeight
                                                customCalories = convertCalValue(customCalories, factor)
                                                customProtein = convertMacroValue(customProtein, factor)
                                                customCarbs = convertMacroValue(customCarbs, factor)
                                                customFat = convertMacroValue(customFat, factor)
                                                customFiber = convertMacroValue(customFiber, factor)
                                                customSodium = convertMacroValue(customSodium, factor)
                                                customPotassium = convertMacroValue(customPotassium, factor)
                                                customCalcium = convertMacroValue(customCalcium, factor)
                                                customIron = convertMacroValue(customIron, factor)
                                                customVitaminC = convertMacroValue(customVitaminC, factor)
                                                customVitaminD = convertMacroValue(customVitaminD, factor)
                                            }
                                            nutritionBasis = "per_100g"
                                        },
                                        label = { Text("Per 100g (Standard)", fontSize = 10.5.sp, fontWeight = if (is100g) FontWeight.Bold else FontWeight.Normal) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    FilterChip(
                                        selected = !is100g,
                                        onClick = {
                                            if (is100g && effWeight != 100.0) {
                                                val factor = effWeight / 100.0
                                                customCalories = convertCalValue(customCalories, factor)
                                                customProtein = convertMacroValue(customProtein, factor)
                                                customCarbs = convertMacroValue(customCarbs, factor)
                                                customFat = convertMacroValue(customFat, factor)
                                                customFiber = convertMacroValue(customFiber, factor)
                                                customSodium = convertMacroValue(customSodium, factor)
                                                customPotassium = convertMacroValue(customPotassium, factor)
                                                customCalcium = convertMacroValue(customCalcium, factor)
                                                customIron = convertMacroValue(customIron, factor)
                                                customVitaminC = convertMacroValue(customVitaminC, factor)
                                                customVitaminD = convertMacroValue(customVitaminD, factor)
                                            }
                                            nutritionBasis = "per_serving"
                                        },
                                        label = { Text("Per Serving (${effWeight.roundToInt()}g)", fontSize = 10.5.sp, fontWeight = if (!is100g) FontWeight.Bold else FontWeight.Normal) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            // Calories & calculated preview
                            val basisLabel = if (is100g) "per 100g" else "per serving (${effWeight.roundToInt()}g)"
                            OutlinedTextField(
                                value = customCalories,
                                onValueChange = { customCalories = it.filter { ch -> ch.isDigit() } },
                                label = { Text("Calories (kcal $basisLabel)", fontSize = 11.sp) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                trailingIcon = {
                                    if (calcCals > 0) {
                                        Text(
                                            text = "calc: $calcCals",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(end = 8.dp)
                                        )
                                    }
                                }
                            )

                            // Macros (Protein, Carbs, Fat)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OutlinedTextField(
                                    value = customProtein,
                                    onValueChange = { customProtein = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                    label = { Text("Protein (g)", fontSize = 10.sp) },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                OutlinedTextField(
                                    value = customCarbs,
                                    onValueChange = { customCarbs = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                    label = { Text("Carbs (g)", fontSize = 10.sp) },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                OutlinedTextField(
                                    value = customFat,
                                    onValueChange = { customFat = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                    label = { Text("Fat (g)", fontSize = 10.sp) },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    shape = RoundedCornerShape(8.dp)
                                )
                            }

                            TextButton(
                                onClick = { showMicrosInDialog = !showMicrosInDialog },
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(vertical = 2.dp)
                            ) {
                                Text(
                                    if (showMicrosInDialog) "Hide Micronutrients" else "+ Edit Micronutrients (Fiber, Sodium...)",
                                    fontSize = 11.sp
                                )
                            }

                            if (showMicrosInDialog) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    OutlinedTextField(
                                        value = customFiber,
                                        onValueChange = { customFiber = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                        label = { Text("Fiber (g)", fontSize = 10.sp) },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    OutlinedTextField(
                                        value = customSodium,
                                        onValueChange = { customSodium = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                        label = { Text("Sodium (mg)", fontSize = 10.sp) },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    OutlinedTextField(
                                        value = customPotassium,
                                        onValueChange = { customPotassium = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                        label = { Text("Potassium (mg)", fontSize = 10.sp) },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    OutlinedTextField(
                                        value = customCalcium,
                                        onValueChange = { customCalcium = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                        label = { Text("Calcium (mg)", fontSize = 10.sp) },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    OutlinedTextField(
                                        value = customIron,
                                        onValueChange = { customIron = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                        label = { Text("Iron (mg)", fontSize = 10.sp) },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    OutlinedTextField(
                                        value = customVitaminC,
                                        onValueChange = { customVitaminC = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                        label = { Text("Vit C (mg)", fontSize = 10.sp) },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    OutlinedTextField(
                                        value = customVitaminD,
                                        onValueChange = { customVitaminD = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                        label = { Text("Vit D (mcg)", fontSize = 10.sp) },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Food Photo & Google Photo Search Launcher
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RemoteFoodImage(
                        url = effectiveFood.imageUrl,
                        fallbackText = effectiveFood.name,
                        modifier = Modifier
                            .size(54.dp)
                            .clickable(onClick = onEditPhoto),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (effectiveFood.imageUrl != null) "Photo saved with item" else "No image attached",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        OutlinedButton(
                            onClick = onEditPhoto,
                            modifier = Modifier.height(32.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Search / Add Google Photo",
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                QuantityInputEditor(
                    baseServingGrams = effectiveFood.servingWeightGrams,
                    servingDescription = effectiveFood.servingDescription,
                    portions = portions,
                    onPortionsChange = { portions = it }
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Macros & Micros for ${totalGrams}g (${roundedPortions}x)",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Calories: ${(effectiveFood.calories * portions).roundToInt()} kcal • P: ${(effectiveFood.proteinGrams * portions).roundToInt()}g • C: ${(effectiveFood.carbsGrams * portions).roundToInt()}g • F: ${(effectiveFood.fatGrams * portions).roundToInt()}g",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Fiber: ${scaledMicros.fiberGrams.roundToInt()}g • Sodium: ${scaledMicros.sodiumMg.roundToInt()}mg • Potassium: ${scaledMicros.potassiumMg.roundToInt()}mg",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Vit C: ${scaledMicros.vitaminCMg.roundToInt()}mg • Vit D: ${scaledMicros.vitaminDMcg.roundToInt()}mcg • Calcium: ${scaledMicros.calciumMg.roundToInt()}mg • Iron: ${(scaledMicros.ironMg * 10).roundToInt() / 10.0}mg",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Meal Slot: *",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (selectedSlot == null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                    )
                    if (selectedSlot == null) {
                        Text(
                            text = "Mandatory — Choose meal",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MealSlot.entries.forEach { slot ->
                        FilterChip(
                            selected = selectedSlot == slot,
                            onClick = { selectedSlot = slot },
                            label = { Text(slot.displayName) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        if (onSaveFavoriteFood != null) {
                            onSaveFavoriteFood(effectiveFood)
                        } else {
                            onToggleFavorite()
                        }
                    },
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = null,
                        tint = if (isFavorite) SecondaryAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isFavorite) "Saved ★" else "+ Favourite",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isFavorite) SecondaryAmber else MaterialTheme.colorScheme.onSurface
                    )
                }

                Button(
                    onClick = {
                        val slot = selectedSlot ?: return@Button
                        if (onConfirmLogFood != null) {
                            onConfirmLogFood(effectiveFood, slot, portions)
                        } else {
                            onConfirmLog(slot, portions)
                        }
                    },
                    enabled = selectedSlot != null,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    if (selectedSlot == null) {
                        Text("Log Meal", fontSize = 12.sp)
                    } else {
                        Text("Log to ${selectedSlot!!.displayName}", fontSize = 12.sp)
                    }
                }
            }
        },
        dismissButton = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onSaveToOfflineDb != null) {
                    TextButton(onClick = { onSaveToOfflineDb(effectiveFood) }) {
                        Text("Save DB", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    TextButton(onClick = onAddToShopping) {
                        Text("+ Shopping", fontSize = 12.sp)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Close", fontSize = 12.sp)
                }
            }
        }
    )
}

@Composable
fun CreateCustomFoodDialog(
    initialName: String = "",
    initialBarcode: String? = null,
    onDismiss: () -> Unit,
    onSaveCustomFood: (FoodItem) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var brand by remember { mutableStateOf(if (initialBarcode != null) "Barcode ($initialBarcode)" else "Custom Food") }
    var category by remember { mutableStateOf("General") }
    var servingDescription by remember { mutableStateOf("1 serving (100g)") }
    var servingWeightGramsText by remember { mutableStateOf("100") }
    var nutritionBasis by remember { mutableStateOf("per_100g") }
    var caloriesText by remember { mutableStateOf("") }
    var proteinText by remember { mutableStateOf("") }
    var carbsText by remember { mutableStateOf("") }
    var fatText by remember { mutableStateOf("") }

    var showMicros by remember { mutableStateOf(false) }
    var fiberText by remember { mutableStateOf("") }
    var sodiumText by remember { mutableStateOf("") }
    var potassiumText by remember { mutableStateOf("") }
    var calciumText by remember { mutableStateOf("") }
    var ironText by remember { mutableStateOf("") }
    var vitaminCText by remember { mutableStateOf("") }
    var vitaminDText by remember { mutableStateOf("") }
    var magnesiumText by remember { mutableStateOf("") }
    var zincText by remember { mutableStateOf("") }
    var vitaminB12Text by remember { mutableStateOf("") }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    val categories = listOf("General", "Breakfast", "Lunch", "Dinner", "Snacks", "Drinks", "Protein", "Dairy", "Fruits & Veggies")

    val p = proteinText.toDoubleOrNull() ?: 0.0
    val c = carbsText.toDoubleOrNull() ?: 0.0
    val f = fatText.toDoubleOrNull() ?: 0.0
    val calculatedCals = (p * 4 + c * 4 + f * 9).roundToInt()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text("Create Custom Food", style = MaterialTheme.typography.titleLarge)
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Name
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; errorMessage = null },
                        label = { Text("Food Name *") },
                        placeholder = { Text("e.g. Homemade Granola") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        isError = errorMessage != null && name.isBlank()
                    )
                }

                // Brand / Source
                item {
                    OutlinedTextField(
                        value = brand,
                        onValueChange = { brand = it },
                        label = { Text("Brand / Source") },
                        placeholder = { Text("e.g. Mom's Recipe, Homemade") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                // Category Selector
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Category",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            categories.forEach { cat ->
                                FilterChip(
                                    selected = category == cat,
                                    onClick = { category = cat },
                                    label = { Text(cat, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                }

                // Serving Info
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = servingDescription,
                            onValueChange = { servingDescription = it },
                            label = { Text("Serving Size / Unit") },
                            placeholder = { Text("1 bowl, 2 slices, 1 bar") },
                            modifier = Modifier.weight(1.2f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = servingWeightGramsText,
                            onValueChange = { servingWeightGramsText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("Serving Weight (g)") },
                            placeholder = { Text("100") },
                            modifier = Modifier.weight(0.8f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true
                        )
                    }
                }

                item {
                    val effW = servingWeightGramsText.toDoubleOrNull()?.coerceAtLeast(1.0) ?: 100.0
                    val is100g = nutritionBasis == "per_100g"

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Enter nutrition values for:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = is100g,
                                onClick = {
                                    if (!is100g && effW != 100.0) {
                                        val factor = 100.0 / effW
                                        caloriesText = convertCalValue(caloriesText, factor)
                                        proteinText = convertMacroValue(proteinText, factor)
                                        carbsText = convertMacroValue(carbsText, factor)
                                        fatText = convertMacroValue(fatText, factor)
                                        fiberText = convertMacroValue(fiberText, factor)
                                        sodiumText = convertMacroValue(sodiumText, factor)
                                        potassiumText = convertMacroValue(potassiumText, factor)
                                        calciumText = convertMacroValue(calciumText, factor)
                                        ironText = convertMacroValue(ironText, factor)
                                        vitaminCText = convertMacroValue(vitaminCText, factor)
                                        vitaminDText = convertMacroValue(vitaminDText, factor)
                                        magnesiumText = convertMacroValue(magnesiumText, factor)
                                        zincText = convertMacroValue(zincText, factor)
                                        vitaminB12Text = convertMacroValue(vitaminB12Text, factor)
                                    }
                                    nutritionBasis = "per_100g"
                                },
                                label = { Text("Per 100g (Standard)", fontSize = 11.sp, fontWeight = if (is100g) FontWeight.Bold else FontWeight.Normal) },
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = !is100g,
                                onClick = {
                                    if (is100g && effW != 100.0) {
                                        val factor = effW / 100.0
                                        caloriesText = convertCalValue(caloriesText, factor)
                                        proteinText = convertMacroValue(proteinText, factor)
                                        carbsText = convertMacroValue(carbsText, factor)
                                        fatText = convertMacroValue(fatText, factor)
                                        fiberText = convertMacroValue(fiberText, factor)
                                        sodiumText = convertMacroValue(sodiumText, factor)
                                        potassiumText = convertMacroValue(potassiumText, factor)
                                        calciumText = convertMacroValue(calciumText, factor)
                                        ironText = convertMacroValue(ironText, factor)
                                        vitaminCText = convertMacroValue(vitaminCText, factor)
                                        vitaminDText = convertMacroValue(vitaminDText, factor)
                                        magnesiumText = convertMacroValue(magnesiumText, factor)
                                        zincText = convertMacroValue(zincText, factor)
                                        vitaminB12Text = convertMacroValue(vitaminB12Text, factor)
                                    }
                                    nutritionBasis = "per_serving"
                                },
                                label = { Text("Per Serving (${effW.roundToInt()}g)", fontSize = 11.sp, fontWeight = if (!is100g) FontWeight.Bold else FontWeight.Normal) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                item {
                    val basisLabel = if (nutritionBasis == "per_100g") "per 100g" else "per serving (${servingWeightGramsText.ifBlank { "100" }}g)"
                    OutlinedTextField(
                        value = caloriesText,
                        onValueChange = { caloriesText = it.filter { ch -> ch.isDigit() }; errorMessage = null },
                        label = { Text("Calories (kcal $basisLabel) *") },
                        placeholder = { Text("e.g. 250") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        trailingIcon = {
                            if (calculatedCals > 0) {
                                Text(
                                    text = "calc: $calculatedCals",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                            }
                        }
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedTextField(
                            value = proteinText,
                            onValueChange = { proteinText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("Protein (g)") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = carbsText,
                            onValueChange = { carbsText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("Carbs (g)") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = fatText,
                            onValueChange = { fatText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text("Fat (g)") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true
                        )
                    }
                }

                item {
                    val effW = servingWeightGramsText.toDoubleOrNull()?.coerceAtLeast(1.0) ?: 100.0
                    val effD = servingDescription.trim().ifEmpty { "1 serving" }
                    val rawCals = caloriesText.toIntOrNull() ?: calculatedCals

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = PrimaryFixedMint.copy(alpha = 0.35f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            if (nutritionBasis == "per_100g") {
                                val ratio = effW / 100.0
                                val servCal = (rawCals * ratio).roundToInt()
                                val servP = ((p * ratio) * 10).roundToInt() / 10.0
                                val servC = ((c * ratio) * 10).roundToInt() / 10.0
                                val servF = ((f * ratio) * 10).roundToInt() / 10.0
                                Text(
                                    text = "➔ 1 Serving ($effD • ${effW.roundToInt()}g) will be logged as:",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "$servCal kcal • P ${servP}g • C ${servC}g • F ${servF}g",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (effW != 100.0) {
                                    Text(
                                        text = "Input is per 100g. Scaled by ${(ratio * 100).roundToInt()}% (${effW.roundToInt()}g / 100g).",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                val cal100 = ((rawCals / effW) * 100.0).roundToInt()
                                val p100 = ((p / effW) * 100.0 * 10).roundToInt() / 10.0
                                val c100 = ((c / effW) * 100.0 * 10).roundToInt() / 10.0
                                val f100 = ((f / effW) * 100.0 * 10).roundToInt() / 10.0
                                Text(
                                    text = "➔ 1 Serving ($effD • ${effW.roundToInt()}g) = $rawCals kcal",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Reference per 100g: $cal100 kcal • P ${p100}g • C ${c100}g • F ${f100}g",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Macro preview summary pills
                item {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Macro Ratio",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("P: ${p}g", fontSize = 11.sp, color = ProteinPillText, fontWeight = FontWeight.Bold)
                                Text("C: ${c}g", fontSize = 11.sp, color = CarbsPillText, fontWeight = FontWeight.Bold)
                                Text("F: ${f}g", fontSize = 11.sp, color = FatPillText, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Optional Micronutrients Toggle
                item {
                    TextButton(
                        onClick = { showMicros = !showMicros },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(if (showMicros) "Hide Micronutrients" else "+ Add Micronutrients (Fiber, Sodium...)")
                        }
                    }
                }

                if (showMicros) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = fiberText,
                                onValueChange = { fiberText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text("Fiber (g)") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = sodiumText,
                                onValueChange = { sodiumText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text("Sodium (mg)") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true
                            )
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = potassiumText,
                                onValueChange = { potassiumText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text("Potassium (mg)") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = calciumText,
                                onValueChange = { calciumText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text("Calcium (mg)") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true
                            )
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = ironText,
                                onValueChange = { ironText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text("Iron (mg)") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = vitaminCText,
                                onValueChange = { vitaminCText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text("Vit C (mg)") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true
                            )
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = vitaminDText,
                                onValueChange = { vitaminDText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text("Vit D (mcg)") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = magnesiumText,
                                onValueChange = { magnesiumText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text("Magnesium (mg)") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true
                            )
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = zincText,
                                onValueChange = { zincText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text("Zinc (mg)") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = vitaminB12Text,
                                onValueChange = { vitaminB12Text = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                label = { Text("Vit B12 (mcg)") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true
                            )
                        }
                    }
                }

                errorMessage?.let { msg ->
                    item {
                        Text(
                            text = msg,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank()) {
                        errorMessage = "Food name is required"
                        return@Button
                    }
                    val cal = caloriesText.toIntOrNull()
                    if (cal == null && calculatedCals == 0) {
                        errorMessage = "Please enter calories or macros"
                        return@Button
                    }
                    val rawCal = cal ?: calculatedCals
                    val effW = servingWeightGramsText.toDoubleOrNull()?.coerceAtLeast(1.0) ?: 100.0
                    val effD = servingDescription.trim().ifEmpty { "1 serving" }
                    val scaleRatio = if (nutritionBasis == "per_100g") effW / 100.0 else 1.0

                    val finalCalories = (rawCal * scaleRatio).roundToInt()
                    val finalProtein = ((p * scaleRatio) * 10).roundToInt() / 10.0
                    val finalCarbs = ((c * scaleRatio) * 10).roundToInt() / 10.0
                    val finalFat = ((f * scaleRatio) * 10).roundToInt() / 10.0

                    val baseMicrosObj = Micronutrients(
                        fiberGrams = fiberText.toDoubleOrNull() ?: 0.0,
                        sodiumMg = sodiumText.toDoubleOrNull() ?: 0.0,
                        potassiumMg = potassiumText.toDoubleOrNull() ?: 0.0,
                        calciumMg = calciumText.toDoubleOrNull() ?: 0.0,
                        ironMg = ironText.toDoubleOrNull() ?: 0.0,
                        vitaminCMg = vitaminCText.toDoubleOrNull() ?: 0.0,
                        vitaminDMcg = vitaminDText.toDoubleOrNull() ?: 0.0,
                        magnesiumMg = magnesiumText.toDoubleOrNull() ?: 0.0,
                        zincMg = zincText.toDoubleOrNull() ?: 0.0,
                        vitaminB12Mcg = vitaminB12Text.toDoubleOrNull() ?: 0.0
                    )

                    val newFood = FoodItem(
                        id = "custom_food_${System.currentTimeMillis()}",
                        name = name.trim(),
                        brandOrSource = brand.trim().ifEmpty { "Custom Food" },
                        barcode = initialBarcode?.trim()?.ifEmpty { null },
                        category = category,
                        servingDescription = effD,
                        servingWeightGrams = effW,
                        macroReferenceWeightGrams = if (nutritionBasis == "per_100g") 100.0 else effW,
                        nutritionBasis = nutritionBasis,
                        baseCalories = rawCal,
                        baseProteinGrams = p,
                        baseCarbsGrams = c,
                        baseFatGrams = f,
                        baseMicros = baseMicrosObj,
                        calories = finalCalories,
                        proteinGrams = finalProtein,
                        carbsGrams = finalCarbs,
                        fatGrams = finalFat,
                        micros = Micronutrients(
                            fiberGrams = ((fiberText.toDoubleOrNull() ?: 0.0) * scaleRatio * 10).roundToInt() / 10.0,
                            sodiumMg = ((sodiumText.toDoubleOrNull() ?: 0.0) * scaleRatio).roundToInt().toDouble(),
                            potassiumMg = ((potassiumText.toDoubleOrNull() ?: 0.0) * scaleRatio).roundToInt().toDouble(),
                            calciumMg = ((calciumText.toDoubleOrNull() ?: 0.0) * scaleRatio).roundToInt().toDouble(),
                            ironMg = ((ironText.toDoubleOrNull() ?: 0.0) * scaleRatio * 10).roundToInt() / 10.0,
                            vitaminCMg = ((vitaminCText.toDoubleOrNull() ?: 0.0) * scaleRatio * 10).roundToInt() / 10.0,
                            vitaminDMcg = ((vitaminDText.toDoubleOrNull() ?: 0.0) * scaleRatio * 10).roundToInt() / 10.0,
                            magnesiumMg = ((magnesiumText.toDoubleOrNull() ?: 0.0) * scaleRatio).roundToInt().toDouble(),
                            zincMg = ((zincText.toDoubleOrNull() ?: 0.0) * scaleRatio * 10).roundToInt() / 10.0,
                            vitaminB12Mcg = ((vitaminB12Text.toDoubleOrNull() ?: 0.0) * scaleRatio * 10).roundToInt() / 10.0
                        ),
                        isVerified = false
                    )
                    onSaveCustomFood(newFood)
                }
            ) {
                Text("Save Food")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun UsdaStatusAndKeyDialog(
    usdaStatus: UsdaStatus,
    onDismiss: () -> Unit,
    onTestConnection: (String) -> Unit,
    onSaveKey: (String) -> Unit
) {
    val uriHandler = LocalUriHandler.current
    var keyInput by remember { mutableStateOf(PublicFoodDataSource.customApiKey ?: "") }
    var isTesting by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Dns,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "USDA FoodData Central API",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Live status card
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = when (usdaStatus.status) {
                        UsdaHealthStatus.ONLINE -> PrimaryFixedMint.copy(alpha = 0.12f)
                        UsdaHealthStatus.RATE_LIMITED -> SecondaryAmber.copy(alpha = 0.15f)
                        UsdaHealthStatus.UNAUTHORIZED, UsdaHealthStatus.ERROR -> MaterialTheme.colorScheme.error.copy(alpha = 0.12f)
                        UsdaHealthStatus.IDLE -> MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(
                                        color = when (usdaStatus.status) {
                                            UsdaHealthStatus.ONLINE -> PrimaryFixedMint
                                            UsdaHealthStatus.RATE_LIMITED -> SecondaryAmber
                                            UsdaHealthStatus.UNAUTHORIZED, UsdaHealthStatus.ERROR -> MaterialTheme.colorScheme.error
                                            UsdaHealthStatus.IDLE -> MaterialTheme.colorScheme.outline
                                        },
                                        shape = CircleShape
                                    )
                            )
                            Text(
                                text = when (usdaStatus.status) {
                                    UsdaHealthStatus.ONLINE -> "API Status: Online (HTTP 200)"
                                    UsdaHealthStatus.RATE_LIMITED -> "API Status: Rate Limited (HTTP 429)"
                                    UsdaHealthStatus.UNAUTHORIZED -> "API Status: Unauthorized (HTTP 403)"
                                    UsdaHealthStatus.ERROR -> "API Status: Connection Error"
                                    UsdaHealthStatus.IDLE -> "API Status: Standby"
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = when (usdaStatus.status) {
                                    UsdaHealthStatus.ONLINE -> MaterialTheme.colorScheme.primary
                                    UsdaHealthStatus.RATE_LIMITED -> SecondaryAmber
                                    UsdaHealthStatus.UNAUTHORIZED, UsdaHealthStatus.ERROR -> MaterialTheme.colorScheme.error
                                    UsdaHealthStatus.IDLE -> MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                        Text(
                            text = usdaStatus.message,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (usdaStatus.lastCheckedTimestamp > 0L) {
                            val timeStr = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
                                .format(java.util.Date(usdaStatus.lastCheckedTimestamp))
                            Text(
                                text = "Last response: $timeStr • Key: ${if (usdaStatus.activeKeyIsCustom) "Custom Personal Key" else "Shared DEMO_KEY"}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }

                Text(
                    text = "The shared DEMO_KEY is limited to 30 req/hr across all users and gets rate-limited (429). Enter your free personal data.gov API key (1,000 req/hr):",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            uriHandler.openUri("https://fdc.nal.usda.gov/api-key-signup.html")
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Get Free USDA API Key (data.gov)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Icon(
                            imageVector = Icons.Default.OpenInNew,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = keyInput,
                    onValueChange = { keyInput = it },
                    label = { Text("Personal USDA API Key") },
                    placeholder = { Text("Leave blank for DEMO_KEY") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedButton(
                    onClick = {
                        isTesting = true
                        onTestConnection(keyInput)
                        coroutineScope.launch {
                            delay(1200)
                            isTesting = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isTesting
                ) {
                    if (isTesting) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Testing Connection...")
                    } else {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Test Connection Now")
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSaveKey(keyInput) }) {
                Text("Save Key")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
