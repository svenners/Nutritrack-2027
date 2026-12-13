package com.nutritrack.app.ui.screens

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nutritrack.app.data.FoodItem
import com.nutritrack.app.data.MealSlot
import com.nutritrack.app.data.PublicFoodDataSource
import com.nutritrack.app.data.Recipe
import com.nutritrack.app.data.RecipeIngredient
import com.nutritrack.app.ui.theme.CarbsPillBg
import com.nutritrack.app.ui.theme.CarbsPillText
import com.nutritrack.app.ui.theme.FatPillBg
import com.nutritrack.app.ui.theme.FatPillText
import com.nutritrack.app.ui.theme.OnPrimaryFixedDark
import com.nutritrack.app.ui.theme.PrimaryFixedMint
import com.nutritrack.app.ui.theme.ProteinPillBg
import com.nutritrack.app.ui.theme.ProteinPillText
import com.nutritrack.app.ui.theme.SecondaryAmber
import com.nutritrack.app.ui.theme.SecondaryFixedPeach
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun RecipesScreen(
    recipes: List<Recipe>,
    favoriteFoods: List<FoodItem> = emptyList(),
    onPortionAndLogRecipe: (Recipe, Double, MealSlot) -> Unit,
    onAddRecipeToShoppingList: (Recipe) -> Unit,
    onCreateRecipe: (String, String, Int, Int, List<RecipeIngredient>, Double?) -> Unit,
    onUpdateRecipe: (Recipe) -> Unit = {},
    onDeleteRecipe: (String) -> Unit,
    onDuplicateRecipe: (String, String?) -> Recipe? = { _, _ -> null }
) {
    var portionModalRecipe by remember { mutableStateOf<Recipe?>(null) }
    var showCreateRecipeDialog by remember { mutableStateOf(false) }
    var editingRecipe by remember { mutableStateOf<Recipe?>(null) }
    var forkingRecipe by remember { mutableStateOf<Recipe?>(null) }
    var toastMessage by remember { mutableStateOf<String?>(null) }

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Banner Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.RestaurantMenu,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Meal Prep & Recipe Vault",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Button(
                            onClick = { showCreateRecipeDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New Batch", fontSize = 12.sp)
                        }
                    }
                }
            }

            // Recipes List
            if (recipes.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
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
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.RestaurantMenu,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                            Text(
                                text = "No Custom Recipes Yet",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Create batch meal preps, homemade meals, or family recipes. NutriTrack automatically calculates calories, macros, and generates shopping lists.",
                                fontSize = 12.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = { showCreateRecipeDialog = true },
                                shape = CircleShape,
                                modifier = Modifier.padding(top = 8.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Create Your First Recipe")
                            }
                        }
                    }
                }
            } else {
                items(recipes, key = { it.id }) { recipe ->
                    RecipeBatchCard(
                        recipe = recipe,
                        onPortionClick = { portionModalRecipe = recipe },
                        onRepeatOnePortion = {
                            portionModalRecipe = recipe
                        },
                        onAddIngredientsToShopping = {
                            onAddRecipeToShoppingList(recipe)
                            toastMessage = "Added ${recipe.ingredients.size} ingredients from ${recipe.name} to Shopping List!"
                        },
                        onEdit = { editingRecipe = recipe },
                        onFork = { forkingRecipe = recipe },
                        onDelete = { onDeleteRecipe(recipe.id) }
                    )
                }
            }
        }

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

    portionModalRecipe?.let { recipe ->
        PortionRecipeDialog(
            recipe = recipe,
            onDismiss = { portionModalRecipe = null },
            onConfirmPortion = { portions, slot ->
                onPortionAndLogRecipe(recipe, portions, slot)
                portionModalRecipe = null
                toastMessage = "Logged ${portions}x portion of ${recipe.name} to ${slot.displayName}!"
            }
        )
    }

    if (showCreateRecipeDialog) {
        RecipeEditorDialog(
            initialRecipe = null,
            favoriteFoods = favoriteFoods,
            onDismiss = { showCreateRecipeDialog = false },
            onSaveRecipe = { name, desc, servings, prepMins, ingredients, cookedWeight ->
                onCreateRecipe(name, desc, servings, prepMins, ingredients, cookedWeight)
                showCreateRecipeDialog = false
                toastMessage = "Created recipe '$name' ($servings portions)!"
            }
        )
    }

    editingRecipe?.let { recipe ->
        RecipeEditorDialog(
            initialRecipe = recipe,
            favoriteFoods = favoriteFoods,
            onDismiss = { editingRecipe = null },
            onSaveRecipe = { name, desc, servings, prepMins, ingredients, cookedWeight ->
                val updated = recipe.copy(
                    name = name,
                    description = desc,
                    totalServings = servings,
                    prepTimeMinutes = prepMins,
                    ingredients = ingredients,
                    cookedWeightGrams = cookedWeight
                )
                onUpdateRecipe(updated)
                editingRecipe = null
                toastMessage = "Updated recipe '$name' ($servings portions)!"
            }
        )
    }

    forkingRecipe?.let { recipeToFork ->
        ForkRecipeDialog(
            recipe = recipeToFork,
            onDismiss = { forkingRecipe = null },
            onConfirmFork = { newName, openInEditor ->
                val duplicated = onDuplicateRecipe(recipeToFork.id, newName)
                forkingRecipe = null
                toastMessage = "Duplicated recipe as '$newName'!"
                if (openInEditor && duplicated != null) {
                    editingRecipe = duplicated
                }
            }
        )
    }
}

@Composable
private fun RecipeBatchCard(
    recipe: Recipe,
    onPortionClick: () -> Unit,
    onRepeatOnePortion: () -> Unit,
    onAddIngredientsToShopping: () -> Unit,
    onEdit: () -> Unit,
    onFork: () -> Unit,
    onDelete: () -> Unit
) {
    val micros = recipe.microsPerServing
    var expanded by remember(recipe.id) { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Compact Always-Visible Header Row: Title, Calories/Portion, Expand Chevron
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = recipe.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${recipe.totalServings} portion${if (recipe.totalServings > 1) "s" else ""} • ${recipe.ingredients.size} ingredients",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${recipe.caloriesPerServing} kcal",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = "P:${recipe.proteinPerServing.roundToInt()}g C:${recipe.carbsPerServing.roundToInt()}g F:${recipe.fatPerServing.roundToInt()}g",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (expanded) "Collapse recipe" else "Expand recipe",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Expanded Details: Description, Badges, Macros/Micros, Ingredients, and Actions
            androidx.compose.animation.AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .horizontalScroll(rememberScrollState())
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = SecondaryFixedPeach.copy(alpha = 0.7f)
                            ) {
                                Text(
                                    text = "${recipe.totalServings} Portion${if (recipe.totalServings > 1) "s" else ""}",
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SecondaryAmber,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            if (recipe.prepTimeMinutes > 0) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = PrimaryFixedMint.copy(alpha = 0.6f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Schedule,
                                            contentDescription = null,
                                            modifier = Modifier.size(11.dp),
                                            tint = OnPrimaryFixedDark
                                        )
                                        Text(
                                            text = "${recipe.prepTimeMinutes}m",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = OnPrimaryFixedDark,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                            if (recipe.timesLogged > 0) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                                ) {
                                    Text(
                                        text = "Logged ${recipe.timesLogged}x",
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            IconButton(
                                onClick = onFork,
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Duplicate & Fork recipe",
                                    modifier = Modifier.size(15.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = onEdit,
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit recipe",
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = onDelete,
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Delete recipe",
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.outline
                                )
                            }
                        }
                    }

                    if (recipe.description.isNotBlank()) {
                        Text(
                            text = recipe.description,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Per-portion Macros & Key Micros
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MacroColoredPill("${recipe.proteinPerServing.roundToInt()}g Protein", ProteinPillBg, ProteinPillText)
                        MacroColoredPill("${recipe.carbsPerServing.roundToInt()}g Carbs", CarbsPillBg, CarbsPillText)
                        MacroColoredPill("${recipe.fatPerServing.roundToInt()}g Fat", FatPillBg, FatPillText)
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Text(
                                text = "Fiber ${micros.fiberGrams.roundToInt()}g • K ${micros.potassiumMg.roundToInt()}mg • Fe ${(micros.ironMg * 10).roundToInt() / 10.0}mg",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Ingredients Summary Box with Cooked Weight Scaler display
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            val weightSummary = if (recipe.cookedWeightGrams != null) {
                                "Raw: ${recipe.rawWeightGrams.roundToInt()}g • Cooked Yield: ${recipe.cookedWeightGrams.roundToInt()}g (${recipe.yieldPercentage}% yield • ${recipe.caloriesPer100gCooked} kcal / 100g)"
                            } else {
                                "Batch Ingredients (${recipe.batchWeightGrams.roundToInt()}g raw total • ${recipe.caloriesPerServing} kcal/portion):"
                            }
                            Text(
                                text = weightSummary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            recipe.ingredients.forEach { ing ->
                                Text(
                                    text = "• ${ing.foodItem.name}: ${ing.amountGrams.roundToInt()}g (${ing.calories} kcal)",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Action Buttons: Portion Out | Repeat Now | + Shopping List
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onPortionClick,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PieChart,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Portion Out", fontSize = 12.sp)
                        }

                        OutlinedButton(
                            onClick = onRepeatOnePortion,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Replay,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Repeat 1x", fontSize = 12.sp)
                        }

                        OutlinedButton(
                            onClick = onAddIngredientsToShopping,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddShoppingCart,
                                contentDescription = "Add ingredients to shopping list",
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PortionRecipeDialog(
    recipe: Recipe,
    initialSlot: MealSlot? = null,
    onDismiss: () -> Unit,
    onConfirmPortion: (Double, MealSlot) -> Unit
) {
    var portions by remember { mutableDoubleStateOf(1.0) }
    var targetSlot by remember(initialSlot) { mutableStateOf<MealSlot?>(initialSlot) }
    var portionMode by remember { mutableStateOf("portions") } // "portions" or "cooked_weight"
    var cookedGramsText by remember {
        mutableStateOf(
            recipe.cookedWeightGrams?.let { ((it / recipe.totalServings).roundToInt()).toString() } ?: ""
        )
    }

    val recipeFood = remember(recipe) { recipe.toFoodItem() }
    val totalGrams = (recipeFood.servingWeightGrams * portions).roundToInt()
    val scaledKcal = (recipe.caloriesPerServing * portions).roundToInt()
    val scaledPro = (recipe.proteinPerServing * portions).roundToInt()
    val scaledCarbs = (recipe.carbsPerServing * portions).roundToInt()
    val scaledFat = (recipe.fatPerServing * portions).roundToInt()
    val scaledMicros = recipe.microsPerServing.scale(portions)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Portion Out Recipe & Scale", fontWeight = FontWeight.Bold)
                val weightSub = if (recipe.cookedWeightGrams != null) {
                    "${recipe.name} • Cooked Yield: ${recipe.cookedWeightGrams.roundToInt()}g (${recipe.yieldPercentage}% yield • ${recipe.totalServings} servings)"
                } else {
                    "${recipe.name} • Batch: ${recipe.batchWeightGrams.roundToInt()}g raw • ${recipe.totalServings} servings"
                }
                Text(
                    text = weightSub,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Mode Selector: By Servings vs Total Cooked Weight Scaler
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = portionMode == "portions",
                        onClick = { portionMode = "portions" },
                        label = { Text("By Servings (1/${recipe.totalServings})", fontSize = 11.sp) }
                    )
                    FilterChip(
                        selected = portionMode == "cooked_weight",
                        onClick = {
                            portionMode = "cooked_weight"
                            if (cookedGramsText.isBlank()) {
                                val defGrams = (recipe.effectiveWeightGrams / recipe.totalServings).roundToInt()
                                cookedGramsText = defGrams.toString()
                                portions = (defGrams.toDouble() / recipe.effectiveWeightGrams) * recipe.totalServings
                            }
                        },
                        label = { Text("⚖️ Cooked Weight Scaler", fontSize = 11.sp) }
                    )
                }

                if (portionMode == "portions") {
                    QuantityInputEditor(
                        baseServingGrams = recipeFood.servingWeightGrams,
                        servingDescription = recipeFood.servingDescription,
                        portions = portions,
                        onPortionsChange = { portions = it }
                    )
                } else {
                    // Total Cooked Weight Scaler interactive input
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Weighed Cooked Portion on Plate:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            OutlinedTextField(
                                value = cookedGramsText,
                                onValueChange = { input ->
                                    val filtered = input.filter { it.isDigit() || it == '.' }
                                    cookedGramsText = filtered
                                    val g = filtered.toDoubleOrNull() ?: 0.0
                                    val batchTotal = recipe.effectiveWeightGrams.coerceAtLeast(1.0)
                                    portions = (g / batchTotal) * recipe.totalServings
                                },
                                label = { Text("Cooked Weight (grams)") },
                                placeholder = { Text("e.g. 250") },
                                suffix = { Text("g cooked", fontSize = 11.sp) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            val effBatch = recipe.effectiveWeightGrams.roundToInt()
                            val isCookedDefined = recipe.cookedWeightGrams != null
                            Text(
                                text = if (isCookedDefined) {
                                    "Scaled against total cooked yield of ${effBatch}g (${recipe.caloriesPer100gCooked} kcal / 100g cooked)."
                                } else {
                                    "Scaling against raw recipe batch of ${effBatch}g. (Set Cooked Weight in recipe edit for exact post-cooking moisture yield)."
                                },
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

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
                            text = "Portion Nutrition (${totalGrams}g / ${(portions * 100).roundToInt() / 100.0}x serving):",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "$scaledKcal kcal • Protein: ${scaledPro}g • Carbs: ${scaledCarbs}g • Fat: ${scaledFat}g",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Fiber: ${scaledMicros.fiberGrams.roundToInt()}g • Potassium: ${scaledMicros.potassiumMg.roundToInt()}mg • Iron: ${(scaledMicros.ironMg * 10).roundToInt() / 10.0}mg • Calcium: ${scaledMicros.calciumMg.roundToInt()}mg",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Log to Meal Slot:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (targetSlot == null) {
                        Text(
                            text = "* Mandatory (Choose meal)",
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
                            selected = targetSlot == slot,
                            onClick = { targetSlot = slot },
                            label = { Text(slot.displayName) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            val validSlot = targetSlot
            Button(
                onClick = {
                    if (validSlot != null) {
                        onConfirmPortion(portions, validSlot)
                    }
                },
                enabled = validSlot != null
            ) {
                Text(if (validSlot != null) "Log ${totalGrams}g ($scaledKcal kcal)" else "Select Meal Slot")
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
private fun IngredientRow(
    ingredient: RecipeIngredient,
    onAmountChange: (Double) -> Unit,
    onRemove: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ingredient.foodItem.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${ingredient.foodItem.brandOrSource} • ${ingredient.calories} kcal (${ingredient.proteinGrams.roundToInt()}g P • ${ingredient.carbsGrams.roundToInt()}g C • ${ingredient.fatGrams.roundToInt()}g F)",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Remove ingredient",
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            // Stepper and amount input
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Amount:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                IconButton(
                    onClick = {
                        val newAmount = (ingredient.amountGrams - 25.0).coerceAtLeast(5.0)
                        onAmountChange(newAmount)
                    },
                    modifier = Modifier.size(28.dp)
                ) {
                    Text("-25", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }

                IconButton(
                    onClick = {
                        val newAmount = (ingredient.amountGrams - 10.0).coerceAtLeast(5.0)
                        onAmountChange(newAmount)
                    },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(imageVector = Icons.Default.Remove, contentDescription = "-10g", modifier = Modifier.size(14.dp))
                }

                OutlinedTextField(
                    value = if (ingredient.amountGrams % 1.0 == 0.0) ingredient.amountGrams.toInt().toString() else ingredient.amountGrams.toString(),
                    onValueChange = { input ->
                        val parsed = input.toDoubleOrNull()
                        if (parsed != null && parsed >= 0) {
                            onAmountChange(parsed)
                        }
                    },
                    modifier = Modifier.width(92.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    suffix = { Text("g", fontSize = 11.sp) },
                    textStyle = LocalTextStyle.current.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                )

                IconButton(
                    onClick = {
                        val newAmount = ingredient.amountGrams + 10.0
                        onAmountChange(newAmount)
                    },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "+10g", modifier = Modifier.size(14.dp))
                }

                IconButton(
                    onClick = {
                        val newAmount = ingredient.amountGrams + 25.0
                        onAmountChange(newAmount)
                    },
                    modifier = Modifier.size(28.dp)
                ) {
                    Text("+25", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.weight(1f))

                // Quick preset button: 1 serving
                val servGrams = ingredient.foodItem.servingWeightGrams.roundToInt().coerceAtLeast(10)
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier.clickable {
                        onAmountChange(servGrams.toDouble())
                    }
                ) {
                    Text(
                        text = "1 serv (${servGrams}g)",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun RecipeEditorDialog(
    initialRecipe: Recipe? = null,
    favoriteFoods: List<FoodItem> = emptyList(),
    onDismiss: () -> Unit,
    onSaveRecipe: (String, String, Int, Int, List<RecipeIngredient>, Double?) -> Unit
) {
    val isEditing = initialRecipe != null

    var name by remember { mutableStateOf(initialRecipe?.name ?: "Custom Meal Prep") }
    var description by remember { mutableStateOf(initialRecipe?.description ?: "Homemade balanced recipe") }
    var servings by remember { mutableIntStateOf(initialRecipe?.totalServings ?: 4) }
    var prepMinutes by remember { mutableIntStateOf(initialRecipe?.prepTimeMinutes ?: 20) }
    var cookedWeightText by remember {
        mutableStateOf(
            initialRecipe?.cookedWeightGrams?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() } ?: ""
        )
    }

    val catalog = remember(favoriteFoods) {
        (favoriteFoods + PublicFoodDataSource.verifiedCatalog).distinctBy { it.id }
    }

    val selectedIngredients = remember {
        mutableStateListOf<RecipeIngredient>().apply {
            if (initialRecipe != null) {
                addAll(initialRecipe.ingredients)
            } else {
                val salmon = catalog.firstOrNull { it.id == "usda_175167" } ?: catalog[0]
                val quinoa = catalog.firstOrNull { it.id == "usda_168878" } ?: catalog.getOrElse(1) { catalog[0] }
                add(RecipeIngredient("new_1", salmon, 300.0))
                add(RecipeIngredient("new_2", quinoa, 250.0))
            }
        }
    }

    // Ingredient Search State
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var isSearchingOnline by remember { mutableStateOf(false) }
    var searchResults by remember { mutableStateOf<List<FoodItem>>(emptyList()) }

    val categories = listOf("All", "Favorites ★", "Produce", "Meat & Seafood", "Dairy & Eggs", "Grains & Bakery", "Pantry")

    LaunchedEffect(searchQuery, selectedCategory, favoriteFoods) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            val baseList = when (selectedCategory) {
                "Favorites ★" -> favoriteFoods
                "All" -> catalog
                else -> catalog.filter { it.category.equals(selectedCategory, ignoreCase = true) }
            }
            searchResults = baseList.take(20)
            isSearchingOnline = false
        } else {
            val localMatches = PublicFoodDataSource.searchLocalCatalog(q)
            val favMatches = favoriteFoods.filter {
                it.name.contains(q, ignoreCase = true) || it.brandOrSource.contains(q, ignoreCase = true)
            }
            searchResults = (favMatches + localMatches).distinctBy { it.id }

            if (q.length >= 2) {
                isSearchingOnline = true
                delay(350)
                try {
                    val remote = PublicFoodDataSource.searchPublicDatabases(q)
                    searchResults = (searchResults + remote).distinctBy { it.id }
                } catch (_: Exception) {
                } finally {
                    isSearchingOnline = false
                }
            }
        }
    }

    val parsedCookedWeight = cookedWeightText.toDoubleOrNull()?.takeIf { it > 0.0 }
    val previewRecipe = Recipe(
        id = initialRecipe?.id ?: "preview",
        name = name.ifBlank { "Recipe" },
        description = description,
        totalServings = servings.coerceAtLeast(1),
        prepTimeMinutes = prepMinutes.coerceAtLeast(5),
        ingredients = selectedIngredients.toList(),
        cookedWeightGrams = parsedCookedWeight
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (isEditing) Icons.Default.Edit else Icons.Default.RestaurantMenu,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (isEditing) "Edit Recipe: $name" else "Create Recipe & Portion Batch",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Name & Description
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Recipe Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description / Preparation Notes") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Servings & Prep time
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Batch Portions:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(1, 2, 4, 6, 8).forEach { count ->
                            FilterChip(
                                selected = servings == count,
                                onClick = { servings = count },
                                label = { Text("$count", fontSize = 11.sp) }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Prep Time:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(15, 20, 30, 45, 60).forEach { mins ->
                            FilterChip(
                                selected = prepMinutes == mins,
                                onClick = { prepMinutes = mins },
                                label = { Text("${mins}m", fontSize = 11.sp) }
                            )
                        }
                    }
                }

                // Total Cooked Weight Scaler input
                OutlinedTextField(
                    value = cookedWeightText,
                    onValueChange = { cookedWeightText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Total Cooked Weight (optional)") },
                    placeholder = { Text("e.g. 850 (weigh entire dish after cooking)") },
                    suffix = { Text("g", fontSize = 12.sp) },
                    supportingText = {
                        val cookedVal = cookedWeightText.toDoubleOrNull()
                        val rawVal = previewRecipe.batchWeightGrams
                        if (cookedVal != null && cookedVal > 0 && rawVal > 0) {
                            val yield = ((cookedVal / rawVal) * 100).roundToInt()
                            val kcal100 = ((previewRecipe.batchCalories / cookedVal) * 100.0).roundToInt()
                            Text("Cooked yield: $yield% (Raw ${rawVal.roundToInt()}g → Cooked ${cookedVal.roundToInt()}g) • $kcal100 kcal / 100g cooked")
                        } else {
                            Text("Raw ingredients sum to ${rawVal.roundToInt()}g. Enter cooked weight to account for moisture loss.")
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Batch Ingredients section with custom grams
                Text(
                    text = "Recipe Ingredients (${selectedIngredients.size} items • ${previewRecipe.batchWeightGrams.roundToInt()}g raw):",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (selectedIngredients.isEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No ingredients added yet. Search below to add ingredients from local catalog, Open Food Facts, or USDA.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                } else {
                    selectedIngredients.forEachIndexed { index, ingredient ->
                        IngredientRow(
                            ingredient = ingredient,
                            onAmountChange = { newGrams ->
                                selectedIngredients[index] = ingredient.copy(amountGrams = newGrams)
                            },
                            onRemove = {
                                selectedIngredients.removeAt(index)
                            }
                        )
                    }
                }

                // Full Ingredient Search Section (Local + USDA + Open Food Facts)
                Text(
                    text = "Add Ingredients (Catalog, USDA & Open Food Facts):",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search ingredients...") },
                    placeholder = { Text("e.g. chicken breast, olive oil, oats", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear search",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (isSearchingOnline) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                        Text(
                            text = "Searching Open Food Facts & USDA...",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Quick category filter chips
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, fontSize = 11.sp) }
                        )
                    }
                }

                // Search Results
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 240.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (searchResults.isEmpty()) {
                        Text(
                            text = if (isSearchingOnline) "Searching databases..." else "No foods found. Try another search keyword.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        searchResults.forEach { food ->
                            val existing = selectedIngredients.find { it.foodItem.id == food.id }
                            Card(
                                shape = RoundedCornerShape(8.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = food.name,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${food.brandOrSource} • ${food.calories} kcal / ${food.servingWeightGrams.roundToInt()}g • ${food.proteinGrams.roundToInt()}g P",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(6.dp))

                                    if (existing != null) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = PrimaryFixedMint.copy(alpha = 0.35f),
                                            modifier = Modifier.clickable {
                                                val idx = selectedIngredients.indexOf(existing)
                                                selectedIngredients[idx] = existing.copy(amountGrams = existing.amountGrams + 50.0)
                                            }
                                        ) {
                                            Text(
                                                text = "✓ ${existing.amountGrams.roundToInt()}g (+50g)",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = OnPrimaryFixedDark,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    } else {
                                        val defaultGrams = food.servingWeightGrams.roundToInt().coerceAtLeast(50)
                                        Button(
                                            onClick = {
                                                selectedIngredients.add(
                                                    RecipeIngredient(
                                                        id = "ing_${System.currentTimeMillis()}_${(100..999).random()}",
                                                        foodItem = food,
                                                        amountGrams = defaultGrams.toDouble()
                                                    )
                                                )
                                            },
                                            shape = RoundedCornerShape(6.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            modifier = Modifier.height(28.dp)
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text("+ ${defaultGrams}g", fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Per-Portion Nutrition Preview Card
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
                        val perPortionWeight = (previewRecipe.effectiveWeightGrams / servings).roundToInt()
                        val cookedLabel = if (previewRecipe.cookedWeightGrams != null) "cooked" else "raw"
                        Text(
                            text = "Per-Portion Nutrition (1/$servings of batch • ${perPortionWeight}g $cookedLabel):",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${previewRecipe.caloriesPerServing} kcal • Protein: ${previewRecipe.proteinPerServing.roundToInt()}g • Carbs: ${previewRecipe.carbsPerServing.roundToInt()}g • Fat: ${previewRecipe.fatPerServing.roundToInt()}g",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        val totalWeightDesc = if (previewRecipe.cookedWeightGrams != null) {
                            "Cooked ${previewRecipe.cookedWeightGrams!!.roundToInt()}g (from ${previewRecipe.rawWeightGrams.roundToInt()}g raw)"
                        } else {
                            "Raw ${previewRecipe.batchWeightGrams.roundToInt()}g"
                        }
                        Text(
                            text = "Batch total: ${previewRecipe.batchCalories} kcal across $totalWeightDesc (${selectedIngredients.size} ingredients)",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSaveRecipe(
                        name,
                        description,
                        servings,
                        prepMinutes,
                        selectedIngredients.toList(),
                        parsedCookedWeight
                    )
                },
                enabled = name.isNotBlank() && selectedIngredients.isNotEmpty()
            ) {
                Text(if (isEditing) "Update Recipe" else "Save Recipe")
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
private fun ForkRecipeDialog(
    recipe: Recipe,
    onDismiss: () -> Unit,
    onConfirmFork: (String, Boolean) -> Unit
) {
    var forkedName by remember { mutableStateOf("${recipe.name} (Fork)") }
    var openInEditor by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text("Duplicate & Fork Recipe", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Create an independent editable copy of '${recipe.name}'. You can modify ingredients, portion counts, and cooked weights without affecting the original recipe.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = forkedName,
                    onValueChange = { forkedName = it },
                    label = { Text("New Recipe Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { openInEditor = !openInEditor }
                ) {
                    Checkbox(
                        checked = openInEditor,
                        onCheckedChange = { openInEditor = it }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Open in recipe editor immediately after duplicating",
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (forkedName.isNotBlank()) {
                        onConfirmFork(forkedName.trim(), openInEditor)
                    }
                },
                enabled = forkedName.isNotBlank()
            ) {
                Text("Duplicate & Fork")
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
private fun CreateRecipeDialog(
    favoriteFoods: List<FoodItem> = emptyList(),
    onDismiss: () -> Unit,
    onSaveRecipe: (String, String, Int, Int, List<RecipeIngredient>, Double?) -> Unit
) {
    RecipeEditorDialog(
        initialRecipe = null,
        favoriteFoods = favoriteFoods,
        onDismiss = onDismiss,
        onSaveRecipe = onSaveRecipe
    )
}
