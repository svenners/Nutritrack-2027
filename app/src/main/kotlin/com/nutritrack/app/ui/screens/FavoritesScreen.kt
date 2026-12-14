package com.nutritrack.app.ui.screens

import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.nutritrack.app.data.FoodItem
import com.nutritrack.app.data.convertCalValue
import com.nutritrack.app.data.convertMacroValue
import com.nutritrack.app.data.MealSlot
import com.nutritrack.app.data.Micronutrients
import com.nutritrack.app.data.NutritionLabelOcrParser
import com.nutritrack.app.data.PublicFoodDataSource
import com.nutritrack.app.ui.components.AddFoodPhotoDialog
import com.nutritrack.app.ui.components.CameraScannerView
import com.nutritrack.app.ui.components.RemoteFoodImage
import com.nutritrack.app.ui.screens.SearchTabMode
import com.nutritrack.app.ui.theme.CarbsPillBg
import com.nutritrack.app.ui.theme.CarbsPillText
import com.nutritrack.app.ui.theme.FatPillBg
import com.nutritrack.app.ui.theme.FatPillText
import com.nutritrack.app.ui.theme.PrimaryFixedMint
import com.nutritrack.app.ui.theme.ProteinPillBg
import com.nutritrack.app.ui.theme.ProteinPillText
import com.nutritrack.app.ui.theme.SecondaryAmber
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun FavoritesScreen(
    favoriteFoods: List<FoodItem>,
    onToggleFavorite: (FoodItem) -> Unit,
    onCreateFavorite: (FoodItem) -> Unit = {},
    onEditFavorite: (FoodItem) -> Unit = {},
    onLogFood: (FoodItem, MealSlot, Double) -> Unit,
    onAddFoodToShoppingList: (FoodItem) -> Unit,
    onUpdateFoodPhoto: (String, String) -> Unit,
    onNavigateToSearch: () -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFoodForModal by remember { mutableStateOf<FoodItem?>(null) }
    var editingFavoriteFood by remember { mutableStateOf<FoodItem?>(null) }
    var photoEditFood by remember { mutableStateOf<FoodItem?>(null) }
    var showCreateFavoriteDialog by remember { mutableStateOf(false) }
    var toastMessage by remember { mutableStateOf<String?>(null) }

    val filteredList = remember(favoriteFoods, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            favoriteFoods
        } else {
            favoriteFoods.filter {
                it.name.contains(q, ignoreCase = true) ||
                    it.brandOrSource.contains(q, ignoreCase = true) ||
                    it.category.contains(q, ignoreCase = true)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = SecondaryAmber,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "Favourites",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "${favoriteFoods.size} saved foods for one-tap logging & shopping",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { showCreateFavoriteDialog = true },
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Add", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }

                        OutlinedButton(
                            onClick = onNavigateToSearch,
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "Find", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Filter favourites...", fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.outline
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Cancel,
                                    contentDescription = "Clear",
                                    tint = MaterialTheme.colorScheme.outline
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.Transparent
                    )
                )
            }

            // Empty State
            if (filteredList.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                modifier = Modifier.size(56.dp),
                                shape = CircleShape,
                                color = SecondaryAmber.copy(alpha = 0.15f)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.StarBorder,
                                        contentDescription = null,
                                        tint = SecondaryAmber,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }

                            Text(
                                text = if (searchQuery.isEmpty()) "No Favourites Yet" else "No matching favourites",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Text(
                                text = if (searchQuery.isEmpty()) {
                                    "Tap the star on any food in Search or Diary to save it here for fast one-tap logging."
                                } else {
                                    "No favorite matches '$searchQuery'. Try a different keyword or browse all catalog items."
                                },
                                fontSize = 12.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = { showCreateFavoriteDialog = true },
                                    shape = CircleShape,
                                    modifier = Modifier.padding(top = 8.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Add Favourite")
                                }

                                OutlinedButton(
                                    onClick = onNavigateToSearch,
                                    shape = CircleShape,
                                    modifier = Modifier.padding(top = 8.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Browse Catalog")
                                }
                            }
                        }
                    }
                }
            } else {
                items(filteredList, key = { it.id }) { item ->
                    FavoriteFoodCard(
                        food = item,
                        onCardClick = { selectedFoodForModal = item },
                        onEditFood = { editingFavoriteFood = item },
                        onToggleFavorite = {
                            onToggleFavorite(item)
                            toastMessage = "Removed ${item.name} from Favourites"
                        },
                        onQuickLog = {
                            selectedFoodForModal = item
                        },
                        onAddToShopping = {
                            onAddFoodToShoppingList(item)
                            toastMessage = "Added ${item.name} to Shopping List!"
                        },
                        onEditPhoto = { photoEditFood = item }
                    )
                }
            }
        }

        // Toast Feedback
        toastMessage?.let { msg ->
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 20.dp),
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

    selectedFoodForModal?.let { food ->
        FoodDetailAndLogDialog(
            food = food,
            isFavorite = true,
            onToggleFavorite = {
                onToggleFavorite(food)
                selectedFoodForModal = null
                toastMessage = "Removed ${food.name} from Favourites"
            },
            onSaveFavoriteFood = { updatedFood ->
                onEditFavorite(updatedFood)
                toastMessage = "Updated ${updatedFood.name} in Favourites!"
            },
            onEditPhoto = { photoEditFood = food },
            onEditFood = {
                val target = food
                selectedFoodForModal = null
                editingFavoriteFood = target
            },
            onDismiss = { selectedFoodForModal = null },
            onConfirmLog = { slot, portions ->
                onLogFood(food, slot, portions)
                selectedFoodForModal = null
                toastMessage = "Logged ${food.name} (${portions}x) to ${slot.displayName}!"
            },
            onConfirmLogFood = { loggedItem, slot, portions ->
                onLogFood(loggedItem, slot, portions)
                selectedFoodForModal = null
                toastMessage = "Logged ${loggedItem.name} (${portions}x) to ${slot.displayName}!"
            },
            onAddToShopping = {
                onAddFoodToShoppingList(food)
                selectedFoodForModal = null
                toastMessage = "Added ${food.name} to Shopping List!"
            }
        )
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

    if (showCreateFavoriteDialog) {
        CreateFavoriteDialog(
            onDismiss = { showCreateFavoriteDialog = false },
            onSaveFavorite = { newFood ->
                onCreateFavorite(newFood)
                showCreateFavoriteDialog = false
                toastMessage = "Added ${newFood.name} to Favourites!"
            }
        )
    }

    editingFavoriteFood?.let { food ->
        EditFavoriteFoodDialog(
            food = food,
            onDismiss = { editingFavoriteFood = null },
            onSaveFavorite = { updatedFood ->
                onEditFavorite(updatedFood)
                editingFavoriteFood = null
                toastMessage = "Updated ${updatedFood.name}!"
            }
        )
    }
}

@Composable
private fun FavoriteFoodCard(
    food: FoodItem,
    onCardClick: () -> Unit,
    onEditFood: () -> Unit,
    onToggleFavorite: () -> Unit,
    onQuickLog: () -> Unit,
    onAddToShopping: () -> Unit,
    onEditPhoto: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onCardClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Food Photo Thumbnail
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onEditPhoto)
                ) {
                    RemoteFoodImage(
                        url = food.imageUrl,
                        fallbackText = food.name.take(2).uppercase(),
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Food Details
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = food.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val servingWeightLabel = if (food.servingWeightGrams % 1.0 == 0.0) "${food.servingWeightGrams.toInt()}g" else "${food.servingWeightGrams}g"
                    val servingDisplay = if (food.servingDescription.contains(servingWeightLabel, ignoreCase = true) ||
                        food.servingDescription.contains("${food.servingWeightGrams.roundToInt()} g", ignoreCase = true)) {
                        food.servingDescription
                    } else if (food.servingDescription.equals("100g", ignoreCase = true) || food.servingDescription.isBlank()) {
                        servingWeightLabel
                    } else {
                        "${food.servingDescription} ($servingWeightLabel)"
                    }

                    Text(
                        text = "${food.brandOrSource} • Serving: $servingDisplay",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Macro Pills
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${food.calories} kcal",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(text = "•", fontSize = 10.sp, color = MaterialTheme.colorScheme.outlineVariant)
                        Text(text = "P ${food.proteinGrams}g", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = ProteinPillText)
                        Text(text = "•", fontSize = 10.sp, color = MaterialTheme.colorScheme.outlineVariant)
                        Text(text = "C ${food.carbsGrams}g", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = CarbsPillText)
                        Text(text = "•", fontSize = 10.sp, color = MaterialTheme.colorScheme.outlineVariant)
                        Text(text = "F ${food.fatGrams}g", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = FatPillText)
                    }

                    if (food.servingWeightGrams != 100.0 && food.servingWeightGrams > 0.0) {
                        Spacer(modifier = Modifier.height(3.dp))
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Text(
                                text = "${food.caloriesPer100g} kcal / 100g",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                // Header Action Buttons: Edit and Star
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onEditFood,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Favourite",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Remove Favourite",
                            tint = SecondaryAmber,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // Finger-friendly Action Row (44dp touch targets)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onAddToShopping,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AddShoppingCart,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Shop", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }

                OutlinedButton(
                    onClick = onEditFood,
                    modifier = Modifier
                        .weight(0.95f)
                        .height(44.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Edit", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = onQuickLog,
                    modifier = Modifier
                        .weight(1.15f)
                        .height(44.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Log Meal", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun CreateFavoriteDialog(
    onDismiss: () -> Unit,
    onSaveFavorite: (FoodItem) -> Unit
) {
    var activeTab by remember { mutableStateOf(0) } // 0 = Custom Food, 1 = Pick from Catalog
    var name by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("Custom Food") }
    var category by remember { mutableStateOf("General") }
    var servingDescription by remember { mutableStateOf("1 serving (100g)") }
    var servingWeightGramsText by remember { mutableStateOf("100") }
    var nutritionBasis by remember { mutableStateOf("per_100g") } // "per_100g" or "per_serving"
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

    // Catalog & Online search tab state
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current

    var catalogSearchQuery by remember { mutableStateOf("") }
    var onlineResults by remember { mutableStateOf<List<FoodItem>>(emptyList()) }
    var isSearchingOnline by remember { mutableStateOf(false) }
    var hasSearchedOnline by remember { mutableStateOf(false) }
    var onlineSearchError by remember { mutableStateOf<String?>(null) }
    var lastSearchedQuery by remember { mutableStateOf("") }
    var catalogViewMode by remember { mutableStateOf("catalog") } // "catalog" or "online"

    // Barcode Scanner & Lookup state
    var barcodeQuery by remember { mutableStateOf("") }
    var barcodeScannedFood by remember { mutableStateOf<FoodItem?>(null) }
    var isLookingUpBarcode by remember { mutableStateOf(false) }
    var barcodeError by remember { mutableStateOf<String?>(null) }

    // Nutrition Label OCR Scanner state
    var labelScannedFood by remember { mutableStateOf<FoodItem?>(null) }
    var isDecodingLabelImage by remember { mutableStateOf(false) }
    var labelOcrError by remember { mutableStateOf<String?>(null) }

    val prefillAndSwitchToCustom: (FoodItem) -> Unit = { item ->
        name = if (item.calories == 0 && item.name.startsWith("Product (")) "" else item.name
        brand = item.brandOrSource
        category = item.category.ifBlank { "General" }
        servingDescription = item.servingDescription.ifBlank { "1 serving (100g)" }
        servingWeightGramsText = if (item.servingWeightGrams % 1.0 == 0.0) item.servingWeightGrams.toInt().toString() else item.servingWeightGrams.toString()
        nutritionBasis = item.nutritionBasis
        caloriesText = if (item.effectiveBaseCalories > 0) item.effectiveBaseCalories.toString() else (if (item.calories > 0) item.calories.toString() else "")
        proteinText = if (item.effectiveBaseProtein > 0.0) (if (item.effectiveBaseProtein % 1.0 == 0.0) item.effectiveBaseProtein.toInt().toString() else item.effectiveBaseProtein.toString()) else (if (item.proteinGrams > 0.0) item.proteinGrams.toString() else "")
        carbsText = if (item.effectiveBaseCarbs > 0.0) (if (item.effectiveBaseCarbs % 1.0 == 0.0) item.effectiveBaseCarbs.toInt().toString() else item.effectiveBaseCarbs.toString()) else (if (item.carbsGrams > 0.0) item.carbsGrams.toString() else "")
        fatText = if (item.effectiveBaseFat > 0.0) (if (item.effectiveBaseFat % 1.0 == 0.0) item.effectiveBaseFat.toInt().toString() else item.effectiveBaseFat.toString()) else (if (item.fatGrams > 0.0) item.fatGrams.toString() else "")
        val m = item.baseMicros ?: item.micros
        fiberText = if (m.fiberGrams > 0) m.fiberGrams.toString() else ""
        sodiumText = if (m.sodiumMg > 0) m.sodiumMg.toString() else ""
        potassiumText = if (m.potassiumMg > 0) m.potassiumMg.toString() else ""
        calciumText = if (m.calciumMg > 0) m.calciumMg.toString() else ""
        ironText = if (m.ironMg > 0) m.ironMg.toString() else ""
        vitaminCText = if (m.vitaminCMg > 0) m.vitaminCMg.toString() else ""
        vitaminDText = if (m.vitaminDMcg > 0) m.vitaminDMcg.toString() else ""
        magnesiumText = if (m.magnesiumMg > 0) m.magnesiumMg.toString() else ""
        zincText = if (m.zincMg > 0) m.zincMg.toString() else ""
        vitaminB12Text = if (m.vitaminB12Mcg > 0) m.vitaminB12Mcg.toString() else ""
        if (m.fiberGrams > 0 || m.sodiumMg > 0 || m.potassiumMg > 0 || m.calciumMg > 0 || m.ironMg > 0 ||
            m.vitaminCMg > 0 || m.vitaminDMcg > 0 || m.magnesiumMg > 0 || m.zincMg > 0 || m.vitaminB12Mcg > 0) {
            showMicros = true
        }
        activeTab = 0
    }

    var pendingGeminiBarcode by remember { mutableStateOf<String?>(null) }
    var pendingGeminiBarcodeDraft by remember { mutableStateOf("") }

    if (pendingGeminiBarcode != null) {
        AlertDialog(
            onDismissRequest = { pendingGeminiBarcode = null },
            title = { Text("Search Google for Barcode?", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "This barcode wasn't found in Open Food Facts. Confirm or edit the barcode below to search Google with Gemini AI:",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = pendingGeminiBarcodeDraft,
                        onValueChange = { pendingGeminiBarcodeDraft = it },
                        label = { Text("Barcode") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = pendingGeminiBarcodeDraft.trim().isNotEmpty(),
                    onClick = {
                        val confirmed = pendingGeminiBarcodeDraft.trim()
                        pendingGeminiBarcode = null
                        barcodeQuery = confirmed
                        coroutineScope.launch {
                            isLookingUpBarcode = true
                            barcodeError = null
                            try {
                                val aiHit = com.nutritrack.app.data.GeminiLabelVisionService.lookupBarcodeWithGoogleSearch(confirmed)
                                if (aiHit != null) {
                                    barcodeScannedFood = aiHit
                                } else {
                                    barcodeError = "No product found on Google for barcode $confirmed."
                                }
                            } catch (e: Exception) {
                                barcodeError = "Web lookup failed: ${e.message}"
                            } finally {
                                isLookingUpBarcode = false
                            }
                        }
                    }
                ) {
                    Text("Search Google")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingGeminiBarcode = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    val handleBarcode: (String) -> Unit = { rawCode ->
        val clean = rawCode.trim()
        if (clean.isNotEmpty()) {
            keyboardController?.hide()
            barcodeQuery = clean
            barcodeError = null
            coroutineScope.launch {
                isLookingUpBarcode = true
                try {
                    val hit = PublicFoodDataSource.lookupByBarcode(clean)
                    if (hit != null) {
                        barcodeScannedFood = hit
                    } else {
                        val newItem = FoodItem(
                            id = "custom_fav_${clean}_${System.currentTimeMillis()}",
                            name = "Product ($clean)",
                            calories = 0,
                            proteinGrams = 0.0,
                            carbsGrams = 0.0,
                            fatGrams = 0.0,
                            servingDescription = "1 serving (100g)",
                            servingWeightGrams = 100.0,
                            category = "General",
                            barcode = clean,
                            brandOrSource = "Barcode ($clean)",
                            isVerified = false
                        )
                        barcodeScannedFood = newItem
                        if (com.nutritrack.app.data.GeminiLabelVisionService.isConfigured) {
                            pendingGeminiBarcode = clean
                            pendingGeminiBarcodeDraft = clean
                        }
                    }
                } catch (e: Exception) {
                    barcodeError = "Lookup failed: ${e.message}"
                } finally {
                    isLookingUpBarcode = false
                }
            }
        }
    }

    val labelImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            coroutineScope.launch {
                isDecodingLabelImage = true
                labelOcrError = null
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
                            val detected = parsed.toFoodItem("Imported Photo")
                            labelScannedFood = detected
                            isDecodingLabelImage = false
                        }
                        .addOnFailureListener { e ->
                            labelOcrError = "Recognition failed: ${e.message}"
                            isDecodingLabelImage = false
                        }
                } else {
                    labelOcrError = "Could not load selected image"
                    isDecodingLabelImage = false
                }
            }
        }
    }

    val catalogSearchResults = remember(catalogSearchQuery) {
        val q = catalogSearchQuery.trim()
        if (q.isEmpty()) {
            PublicFoodDataSource.verifiedCatalog.take(15)
        } else {
            PublicFoodDataSource.searchLocalCatalog(q)
        }
    }

    val performOnlineSearch: () -> Unit = {
        val q = catalogSearchQuery.trim()
        if (q.length >= 2 && !isSearchingOnline) {
            keyboardController?.hide()
            lastSearchedQuery = q
            coroutineScope.launch {
                isSearchingOnline = true
                hasSearchedOnline = true
                onlineSearchError = null
                try {
                    val remote = PublicFoodDataSource.searchPublicDatabases(q)
                    onlineResults = remote
                    catalogViewMode = "online"
                } catch (e: Exception) {
                    onlineSearchError = "Network error: ${e.message}"
                } finally {
                    isSearchingOnline = false
                }
            }
        }
    }

    val categories = listOf("General", "Breakfast", "Lunch", "Dinner", "Snacks", "Drinks", "Protein", "Dairy", "Fruits & Veggies")

    val p = proteinText.toDoubleOrNull() ?: 0.0
    val c = carbsText.toDoubleOrNull() ?: 0.0
    val f = fatText.toDoubleOrNull() ?: 0.0
    val calculatedCals = (p * 4 + c * 4 + f * 9).roundToInt()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = SecondaryAmber
                    )
                    Text("Add Favourite", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        val tabs = listOf(
                            Triple(0, "Custom", Icons.Default.Edit),
                            Triple(1, "Catalog", Icons.Default.Search),
                            Triple(2, "Barcode", Icons.Default.QrCodeScanner),
                            Triple(3, "Label", Icons.Default.DocumentScanner)
                        )
                        tabs.forEach { (index, title, icon) ->
                            val selected = activeTab == index
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(CircleShape)
                                    .clickable { activeTab = index },
                                shape = CircleShape,
                                color = if (selected) MaterialTheme.colorScheme.surfaceContainerLowest else Color.Transparent
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 2.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(12.dp),
                                        tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = title,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        text = {
            when (activeTab) {
                0 -> {
                    // Tab 0: Create Custom Food
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Auto-fill with camera:",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .clickable { activeTab = 2 }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.QrCodeScanner,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(12.dp),
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = "Barcode",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .clickable { activeTab = 3 }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.DocumentScanner,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(12.dp),
                                                    tint = MaterialTheme.colorScheme.onTertiaryContainer
                                                )
                                                Text(
                                                    text = "Label OCR",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it; errorMessage = null },
                            label = { Text("Food Name *") },
                            placeholder = { Text("e.g. Avocado Toast, Protein Shake") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            isError = errorMessage != null && name.isBlank()
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = brand,
                            onValueChange = { brand = it },
                            label = { Text("Brand / Source") },
                            placeholder = { Text("e.g. Homemade, Favorite Cafe") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }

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

                    item {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "1. Serving Size (Household Portion)",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "How you normally portion this food (e.g. 1 scoop, 1 bar, 2 slices):",
                                    fontSize = 10.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = servingDescription,
                                        onValueChange = { servingDescription = it },
                                        label = { Text("Serving Name / Unit") },
                                        placeholder = { Text("1 scoop, 1 bar, 2 slices") },
                                        modifier = Modifier.weight(1.2f),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = servingWeightGramsText,
                                        onValueChange = { servingWeightGramsText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                        label = { Text("Weight (g)") },
                                        placeholder = { Text("30") },
                                        modifier = Modifier.weight(0.8f),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true
                                    )
                                }
                            }
                        }
                    }

                    item {
                        val effW = servingWeightGramsText.toDoubleOrNull()?.coerceAtLeast(1.0) ?: 100.0
                        val is100g = nutritionBasis == "per_100g"

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "2. Nutrition Table Reference Weight",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Select whether the numbers below are from the 100g table or per serving:",
                                    fontSize = 10.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
                    }

                    item {
                        val basisLabel = if (nutritionBasis == "per_100g") "per 100g" else "per serving (${servingWeightGramsText.ifBlank { "100" }}g)"
                        OutlinedTextField(
                            value = caloriesText,
                            onValueChange = { caloriesText = it.filter { ch -> ch.isDigit() }; errorMessage = null },
                            label = { Text("Calories (kcal $basisLabel) *") },
                            placeholder = { Text("e.g. 320") },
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

                    item {
                        TextButton(
                            onClick = { showMicros = !showMicros },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (showMicros) "Hide Micronutrients" else "+ Add Micronutrients (Fiber, Sodium...)")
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

                    if (errorMessage != null) {
                        item {
                            Text(
                                text = errorMessage ?: "",
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
            1 -> {
                    // Tab 1: Pick from Catalog or Online Databases
                    val q = catalogSearchQuery.trim()
                    val displayFoods = if (catalogViewMode == "online" && hasSearchedOnline) {
                        onlineResults
                    } else {
                        catalogSearchResults
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = catalogSearchQuery,
                            onValueChange = {
                                catalogSearchQuery = it
                                if (hasSearchedOnline && it.trim() != lastSearchedQuery) {
                                    hasSearchedOnline = false
                                    onlineResults = emptyList()
                                    catalogViewMode = "catalog"
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Search catalog (tap 🔍 for USDA)...", fontSize = 12.sp) },
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            },
                            trailingIcon = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(end = 6.dp)
                                ) {
                                    if (catalogSearchQuery.isNotEmpty()) {
                                        IconButton(
                                            onClick = {
                                                catalogSearchQuery = ""
                                                onlineResults = emptyList()
                                                hasSearchedOnline = false
                                                catalogViewMode = "catalog"
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Default.Cancel, contentDescription = "Clear", tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(16.dp))
                                        }
                                    }

                                    Surface(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable(
                                                enabled = q.length >= 2 && !isSearchingOnline,
                                                onClick = performOnlineSearch
                                            ),
                                        shape = CircleShape,
                                        color = if (q.length >= 2) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            if (isSearchingOnline) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(12.dp),
                                                    strokeWidth = 2.dp,
                                                    color = MaterialTheme.colorScheme.onPrimary
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Default.Search,
                                                    contentDescription = "Search Online Databases",
                                                    tint = if (q.length >= 2) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.outline,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Text(
                                                    text = "Online",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (q.length >= 2) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.outline
                                                )
                                            }
                                        }
                                    }
                                }
                            },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { performOnlineSearch() }),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )

                        // Helper banner when user types query
                        if (q.length >= 2 && !hasSearchedOnline && !isSearchingOnline) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = performOnlineSearch),
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = "Tap 🔍 Online to search USDA databases for \"$q\"",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        // Online loading indicator
                        if (isSearchingOnline) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Searching USDA databases for \"$lastSearchedQuery\"...", fontSize = 11.sp)
                                }
                            }
                        }

                        // Error text if online query failed
                        onlineSearchError?.let { err ->
                            Text(text = err, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                        }

                        // Source chips when online search was performed
                        if (hasSearchedOnline || onlineResults.isNotEmpty()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(
                                    selected = catalogViewMode == "catalog",
                                    onClick = { catalogViewMode = "catalog" },
                                    label = { Text("Catalog (${catalogSearchResults.size})", fontSize = 11.sp) }
                                )
                                FilterChip(
                                    selected = catalogViewMode == "online",
                                    onClick = { catalogViewMode = "online" },
                                    label = { Text("🌐 Online (${onlineResults.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                                )
                            }
                        }

                        // Food results list
                        if (displayFoods.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (catalogViewMode == "online") "No online results for '$lastSearchedQuery'" else "No catalog items found",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    if (catalogViewMode == "catalog" && q.isNotEmpty() && !hasSearchedOnline) {
                                        Button(
                                            onClick = performOnlineSearch,
                                            shape = CircleShape,
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                        ) {
                                            Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Search online databases", fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(displayFoods, key = { it.id }) { item ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { prefillAndSwitchToCustom(item) }
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(item.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text(
                                                    text = "${item.brandOrSource} • ${item.calories} kcal • ${item.servingDescription}",
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Text("P:${item.proteinGrams.roundToInt()}g", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    Text("C:${item.carbsGrams.roundToInt()}g", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    Text("F:${item.fatGrams.roundToInt()}g", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }

                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                OutlinedButton(
                                                    onClick = { prefillAndSwitchToCustom(item) },
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                                    shape = CircleShape
                                                ) {
                                                    Icon(Icons.Default.Edit, contentDescription = "Edit macros & micros", modifier = Modifier.size(12.dp))
                                                    Spacer(modifier = Modifier.width(3.dp))
                                                    Text("Edit", fontSize = 11.sp)
                                                }

                                                Button(
                                                    onClick = { onSaveFavorite(item) },
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                    shape = CircleShape,
                                                    colors = ButtonDefaults.buttonColors(containerColor = SecondaryAmber)
                                                ) {
                                                    Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(14.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Star", fontSize = 11.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> {
                    // Tab 2: Barcode Scanning & Lookup
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 440.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Point camera at food packaging barcode, or enter numbers below:",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Camera preview for barcode scanning
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(12.dp))
                        ) {
                            CameraScannerView(
                                modifier = Modifier.fillMaxSize(),
                                mode = SearchTabMode.BARCODE,
                                onBarcodeScanned = { code ->
                                    if (!isLookingUpBarcode) {
                                        handleBarcode(code)
                                    }
                                },
                                onNutritionLabelScanned = {}
                            )
                        }

                        // Manual barcode text entry
                        OutlinedTextField(
                            value = barcodeQuery,
                            onValueChange = {
                                barcodeQuery = it.filter { ch -> ch.isDigit() }
                                barcodeError = null
                            },
                            label = { Text("Manual Barcode Number", fontSize = 12.sp) },
                            placeholder = { Text("e.g. 5000112637922", fontSize = 11.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { handleBarcode(barcodeQuery) }),
                            singleLine = true,
                            trailingIcon = {
                                IconButton(
                                    onClick = { handleBarcode(barcodeQuery) },
                                    enabled = barcodeQuery.length >= 6 && !isLookingUpBarcode
                                ) {
                                    if (isLookingUpBarcode) {
                                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                                    } else {
                                        Icon(Icons.Default.Search, contentDescription = "Lookup Barcode", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        )

                        if (isLookingUpBarcode) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Looking up barcode in verified database...", fontSize = 11.sp)
                                }
                            }
                        }

                        barcodeError?.let { err ->
                            Text(text = err, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                        }

                        // Scanned food card result
                        barcodeScannedFood?.let { food ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(food.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text(
                                                text = "${food.brandOrSource} • ${food.calories} kcal • ${food.servingDescription}",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("P: ${food.proteinGrams.roundToInt()}g", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("C: ${food.carbsGrams.roundToInt()}g", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("F: ${food.fatGrams.roundToInt()}g", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        if (food.micros.fiberGrams > 0) {
                                            Text("Fiber: ${food.micros.fiberGrams.roundToInt()}g", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = { onSaveFavorite(food) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = SecondaryAmber)
                                        ) {
                                            Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Save Favourite", fontSize = 11.sp)
                                        }
                                        OutlinedButton(
                                            onClick = { prefillAndSwitchToCustom(food) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Customize", fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                3 -> {
                    // Tab 3: Nutrition Label OCR & Image Import
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 440.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Align nutrition facts label in the camera frame, or import a photo/screenshot:",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Camera preview for nutrition label OCR
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(12.dp))
                        ) {
                            CameraScannerView(
                                modifier = Modifier.fillMaxSize(),
                                mode = SearchTabMode.OCR_LABEL,
                                onBarcodeScanned = {},
                                onNutritionLabelScanned = { food ->
                                    labelScannedFood = food
                                }
                            )
                        }

                        // Photo library import button
                        OutlinedButton(
                            onClick = { labelImagePicker.launch("image/*") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Import Label Photo / Screenshot", fontSize = 12.sp)
                        }

                        if (isDecodingLabelImage) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Reading nutrition label text with ML Kit...", fontSize = 11.sp)
                                }
                            }
                        }

                        labelOcrError?.let { err ->
                            Text(text = err, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                        }

                        // Scanned food card result
                        labelScannedFood?.let { food ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(food.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text(
                                                text = "${food.brandOrSource} • ${food.calories} kcal • ${food.servingDescription}",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("P: ${food.proteinGrams.roundToInt()}g", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("C: ${food.carbsGrams.roundToInt()}g", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("F: ${food.fatGrams.roundToInt()}g", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        if (food.micros.fiberGrams > 0) {
                                            Text("Fiber: ${food.micros.fiberGrams.roundToInt()}g", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = { onSaveFavorite(food) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = SecondaryAmber)
                                        ) {
                                            Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Save Favourite", fontSize = 11.sp)
                                        }
                                        OutlinedButton(
                                            onClick = { prefillAndSwitchToCustom(food) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Customize", fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            when (activeTab) {
                0 -> {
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
                                id = "fav_${System.currentTimeMillis()}",
                                name = name.trim(),
                                brandOrSource = brand.trim().ifEmpty { "Custom Favourite" },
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
                            onSaveFavorite(newFood)
                        }
                    ) {
                        Text("Save to Favourites")
                    }
                }
                2 -> {
                    barcodeScannedFood?.let { food ->
                        Button(onClick = { onSaveFavorite(food) }) {
                            Text("Save to Favourites")
                        }
                    }
                }
                3 -> {
                    labelScannedFood?.let { food ->
                        Button(onClick = { onSaveFavorite(food) }) {
                            Text("Save to Favourites")
                        }
                    }
                }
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
private fun EditFavoriteFoodDialog(
    food: FoodItem,
    onDismiss: () -> Unit,
    onSaveFavorite: (FoodItem) -> Unit
) {
    var name by remember(food.id) { mutableStateOf(food.name) }
    var brand by remember(food.id) { mutableStateOf(food.brandOrSource) }
    var category by remember(food.id) { mutableStateOf(food.category.ifBlank { "General" }) }
    var servingDescription by remember(food.id) { mutableStateOf(food.servingDescription) }
    var servingWeightGramsText by remember(food.id) {
        mutableStateOf(if (food.servingWeightGrams % 1.0 == 0.0) food.servingWeightGrams.toInt().toString() else food.servingWeightGrams.toString())
    }
    var nutritionBasis by remember(food.id) {
        mutableStateOf(food.nutritionBasis)
    }
    var caloriesText by remember(food.id) {
        mutableStateOf(if (food.effectiveBaseCalories > 0) food.effectiveBaseCalories.toString() else "")
    }
    var proteinText by remember(food.id) {
        mutableStateOf(if (food.effectiveBaseProtein > 0.0) (if (food.effectiveBaseProtein % 1.0 == 0.0) food.effectiveBaseProtein.toInt().toString() else food.effectiveBaseProtein.toString()) else "")
    }
    var carbsText by remember(food.id) {
        mutableStateOf(if (food.effectiveBaseCarbs > 0.0) (if (food.effectiveBaseCarbs % 1.0 == 0.0) food.effectiveBaseCarbs.toInt().toString() else food.effectiveBaseCarbs.toString()) else "")
    }
    var fatText by remember(food.id) {
        mutableStateOf(if (food.effectiveBaseFat > 0.0) (if (food.effectiveBaseFat % 1.0 == 0.0) food.effectiveBaseFat.toInt().toString() else food.effectiveBaseFat.toString()) else "")
    }

    val bm = food.baseMicros ?: food.micros
    var showMicros by remember {
        mutableStateOf(
            bm.fiberGrams > 0.0 || bm.sodiumMg > 0.0 ||
            bm.potassiumMg > 0.0 || bm.calciumMg > 0.0 || bm.ironMg > 0.0 ||
            bm.vitaminCMg > 0.0 || bm.vitaminDMcg > 0.0 || bm.magnesiumMg > 0.0 ||
            bm.zincMg > 0.0 || bm.vitaminB12Mcg > 0.0
        )
    }
    var fiberText by remember(food.id) {
        mutableStateOf(if (bm.fiberGrams > 0.0) bm.fiberGrams.toString() else "")
    }
    var sodiumText by remember(food.id) {
        mutableStateOf(if (bm.sodiumMg > 0.0) bm.sodiumMg.toString() else "")
    }
    var potassiumText by remember(food.id) {
        mutableStateOf(if (bm.potassiumMg > 0.0) bm.potassiumMg.toString() else "")
    }
    var calciumText by remember(food.id) {
        mutableStateOf(if (bm.calciumMg > 0.0) bm.calciumMg.toString() else "")
    }
    var ironText by remember(food.id) {
        mutableStateOf(if (bm.ironMg > 0.0) bm.ironMg.toString() else "")
    }
    var vitaminCText by remember(food.id) {
        mutableStateOf(if (bm.vitaminCMg > 0.0) bm.vitaminCMg.toString() else "")
    }
    var vitaminDText by remember(food.id) {
        mutableStateOf(if (bm.vitaminDMcg > 0.0) bm.vitaminDMcg.toString() else "")
    }
    var magnesiumText by remember(food.id) {
        mutableStateOf(if (bm.magnesiumMg > 0.0) bm.magnesiumMg.toString() else "")
    }
    var zincText by remember(food.id) {
        mutableStateOf(if (bm.zincMg > 0.0) bm.zincMg.toString() else "")
    }
    var vitaminB12Text by remember(food.id) {
        mutableStateOf(if (bm.vitaminB12Mcg > 0.0) bm.vitaminB12Mcg.toString() else "")
    }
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
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text("Edit Favourite", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; errorMessage = null },
                        label = { Text("Food Name *") },
                        placeholder = { Text("e.g. Avocado Toast") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        isError = errorMessage != null && name.isBlank()
                    )
                }

                item {
                    OutlinedTextField(
                        value = brand,
                        onValueChange = { brand = it },
                        label = { Text("Brand / Source") },
                        placeholder = { Text("e.g. Homemade, Brand") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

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
                                    selected = category.equals(cat, ignoreCase = true),
                                    onClick = { category = cat },
                                    label = { Text(cat, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "1. Serving Size (Household Portion)",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "How you normally portion this food (e.g. 1 scoop, 1 bar, 2 slices):",
                                fontSize = 10.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = servingDescription,
                                    onValueChange = { servingDescription = it },
                                    label = { Text("Serving Name / Unit") },
                                    placeholder = { Text("1 scoop, 1 bar, 2 slices") },
                                    modifier = Modifier.weight(1.2f),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = servingWeightGramsText,
                                    onValueChange = { servingWeightGramsText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                    label = { Text("Weight (g)") },
                                    placeholder = { Text("30") },
                                    modifier = Modifier.weight(0.8f),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true
                                )
                            }
                        }
                    }
                }

                item {
                    val effW = servingWeightGramsText.toDoubleOrNull()?.coerceAtLeast(1.0) ?: 100.0
                    val is100g = nutritionBasis == "per_100g"

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "2. Nutrition Table Reference Weight",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Select whether the numbers below are from the 100g table or per serving:",
                                fontSize = 10.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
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
                }

                item {
                    val basisLabel = if (nutritionBasis == "per_100g") "per 100g" else "per serving (${servingWeightGramsText.ifBlank { "100" }}g)"
                    OutlinedTextField(
                        value = caloriesText,
                        onValueChange = { caloriesText = it.filter { ch -> ch.isDigit() }; errorMessage = null },
                        label = { Text("Calories (kcal $basisLabel) *") },
                        placeholder = { Text("e.g. 320") },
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

                item {
                    TextButton(
                        onClick = { showMicros = !showMicros },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (showMicros) "Hide Micronutrients" else "+ Micronutrients (Fiber, Sodium...)")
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
                    val effW = servingWeightGramsText.toDoubleOrNull()?.coerceAtLeast(1.0) ?: food.servingWeightGrams
                    val effD = servingDescription.trim().ifEmpty { food.servingDescription }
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

                    val updated = food.copy(
                        name = name.trim(),
                        brandOrSource = brand.trim().ifEmpty { food.brandOrSource },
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
                        micros = food.micros.copy(
                            fiberGrams = ((fiberText.toDoubleOrNull() ?: food.micros.fiberGrams) * scaleRatio * 10).roundToInt() / 10.0,
                            sodiumMg = ((sodiumText.toDoubleOrNull() ?: food.micros.sodiumMg) * scaleRatio).roundToInt().toDouble(),
                            potassiumMg = ((potassiumText.toDoubleOrNull() ?: food.micros.potassiumMg) * scaleRatio).roundToInt().toDouble(),
                            calciumMg = ((calciumText.toDoubleOrNull() ?: food.micros.calciumMg) * scaleRatio).roundToInt().toDouble(),
                            ironMg = ((ironText.toDoubleOrNull() ?: food.micros.ironMg) * scaleRatio * 10).roundToInt() / 10.0,
                            vitaminCMg = ((vitaminCText.toDoubleOrNull() ?: food.micros.vitaminCMg) * scaleRatio * 10).roundToInt() / 10.0,
                            vitaminDMcg = ((vitaminDText.toDoubleOrNull() ?: food.micros.vitaminDMcg) * scaleRatio * 10).roundToInt() / 10.0,
                            magnesiumMg = ((magnesiumText.toDoubleOrNull() ?: food.micros.magnesiumMg) * scaleRatio).roundToInt().toDouble(),
                            zincMg = ((zincText.toDoubleOrNull() ?: food.micros.zincMg) * scaleRatio * 10).roundToInt() / 10.0,
                            vitaminB12Mcg = ((vitaminB12Text.toDoubleOrNull() ?: food.micros.vitaminB12Mcg) * scaleRatio * 10).roundToInt() / 10.0
                        )
                    )
                    onSaveFavorite(updated)
                }
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
