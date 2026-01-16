package com.example.dietplannner.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dietplannner.data.dao.DailyNutritionSummary
import com.example.dietplannner.data.entities.MealEntry
import com.example.dietplannner.data.entities.MealType
import com.example.dietplannner.data.entities.UserProfile
import com.example.dietplannner.data.entities.WaterIntake
import com.example.dietplannner.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    userProfile: UserProfile?,
    dailyNutrition: DailyNutritionSummary?,
    waterIntake: WaterIntake?,
    todayMeals: List<MealEntry>,
    onIncrementWater: () -> Unit,
    onDecrementWater: () -> Unit,
    onAddMeal: (MealType) -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToMealLog: () -> Unit
) {
    val caloriesConsumed = dailyNutrition?.totalCalories ?: 0
    val caloriesTarget = userProfile?.dailyCalorieTarget ?: 2000
    val proteinConsumed = dailyNutrition?.totalProtein ?: 0f
    val proteinTarget = userProfile?.dailyProteinTarget ?: 100
    val carbsConsumed = dailyNutrition?.totalCarbs ?: 0f
    val carbsTarget = userProfile?.dailyCarbsTarget ?: 250
    val fatConsumed = dailyNutrition?.totalFat ?: 0f
    val fatTarget = userProfile?.dailyFatTarget ?: 65

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = getGreeting(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = userProfile?.name?.ifEmpty { "User" } ?: "User",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToProfile) {
                        Icon(Icons.Default.Person, contentDescription = "Profile")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Calorie Progress Card
            item {
                CalorieProgressCard(
                    consumed = caloriesConsumed,
                    target = caloriesTarget,
                    onClick = onNavigateToMealLog
                )
            }

            // Macro Progress Section
            item {
                MacroProgressCard(
                    proteinConsumed = proteinConsumed,
                    proteinTarget = proteinTarget,
                    carbsConsumed = carbsConsumed,
                    carbsTarget = carbsTarget,
                    fatConsumed = fatConsumed,
                    fatTarget = fatTarget
                )
            }

            // Water Intake Card
            item {
                WaterIntakeCard(
                    glasses = waterIntake?.glasses ?: 0,
                    target = waterIntake?.targetGlasses ?: 8,
                    onIncrement = onIncrementWater,
                    onDecrement = onDecrementWater
                )
            }

            // Quick Add Meal Section
            item {
                QuickAddMealSection(onAddMeal = onAddMeal)
            }

            // Today's Meals Summary
            if (todayMeals.isNotEmpty()) {
                item {
                    TodayMealsSummary(
                        meals = todayMeals,
                        onClick = onNavigateToMealLog
                    )
                }
            }
        }
    }
}

@Composable
fun CalorieProgressCard(
    consumed: Int,
    target: Int,
    onClick: () -> Unit
) {
    val progress = if (target > 0) (consumed.toFloat() / target).coerceIn(0f, 1.5f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(1000),
        label = "calorie_progress"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Today's Calories",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "$consumed",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "of $target kcal",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                val remaining = target - consumed
                Text(
                    text = if (remaining > 0) "$remaining remaining" else "${-remaining} over",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (remaining > 0)
                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    else
                        MaterialTheme.colorScheme.error
                )
            }

            // Circular Progress
            Box(
                modifier = Modifier.size(100.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = progress.coerceIn(0f, 1f),
                    animatedProgress = animatedProgress.coerceIn(0f, 1f),
                    isOverTarget = consumed > target
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
fun CircularProgressIndicator(
    progress: Float,
    animatedProgress: Float,
    isOverTarget: Boolean
) {
    val progressColor = if (isOverTarget)
        MaterialTheme.colorScheme.error
    else
        MaterialTheme.colorScheme.primary
    val backgroundColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f)

    Canvas(modifier = Modifier.fillMaxSize()) {
        val strokeWidth = 12.dp.toPx()
        val radius = (size.minDimension - strokeWidth) / 2
        val center = Offset(size.width / 2, size.height / 2)

        // Background circle
        drawCircle(
            color = backgroundColor,
            radius = radius,
            center = center,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        // Progress arc
        drawArc(
            color = progressColor,
            startAngle = -90f,
            sweepAngle = animatedProgress * 360f,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2, radius * 2),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun MacroProgressCard(
    proteinConsumed: Float,
    proteinTarget: Int,
    carbsConsumed: Float,
    carbsTarget: Int,
    fatConsumed: Float,
    fatTarget: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Macros",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            MacroProgressBar(
                label = "Protein",
                consumed = proteinConsumed,
                target = proteinTarget.toFloat(),
                color = Color(0xFF4CAF50),
                unit = "g"
            )

            MacroProgressBar(
                label = "Carbs",
                consumed = carbsConsumed,
                target = carbsTarget.toFloat(),
                color = Color(0xFF2196F3),
                unit = "g"
            )

            MacroProgressBar(
                label = "Fat",
                consumed = fatConsumed,
                target = fatTarget.toFloat(),
                color = Color(0xFFFF9800),
                unit = "g"
            )
        }
    }
}

@Composable
fun MacroProgressBar(
    label: String,
    consumed: Float,
    target: Float,
    color: Color,
    unit: String
) {
    val progress = if (target > 0) (consumed / target).coerceIn(0f, 1f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(800),
        label = "${label}_progress"
    )

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "${consumed.toInt()}$unit / ${target.toInt()}$unit",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = color.copy(alpha = 0.2f)
        )
    }
}

@Composable
fun WaterIntakeCard(
    glasses: Int,
    target: Int,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.WaterDrop,
                    contentDescription = null,
                    tint = Color(0xFF2196F3),
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Water Intake",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = "$glasses of $target glasses",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledIconButton(
                    onClick = onDecrement,
                    modifier = Modifier.size(40.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrease")
                }

                Text(
                    text = "$glasses",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )

                FilledIconButton(
                    onClick = onIncrement,
                    modifier = Modifier.size(40.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = Color(0xFF2196F3)
                    )
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Increase", tint = Color.White)
                }
            }
        }
    }
}

@Composable
fun QuickAddMealSection(onAddMeal: (MealType) -> Unit) {
    Column {
        Text(
            text = "Quick Add",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MealType.entries.forEach { mealType ->
                QuickAddButton(
                    mealType = mealType,
                    onClick = { onAddMeal(mealType) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun QuickAddButton(
    mealType: MealType,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (color, emoji) = when (mealType) {
        MealType.BREAKFAST -> MaterialTheme.colorScheme.primaryContainer to "sunrise"
        MealType.LUNCH -> MaterialTheme.colorScheme.secondaryContainer to "sun"
        MealType.SNACK -> MaterialTheme.colorScheme.tertiaryContainer to "cookie"
        MealType.DINNER -> MaterialTheme.colorScheme.surfaceVariant to "moon"
    }

    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = mealType.displayName,
                style = MaterialTheme.typography.labelMedium,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun TodayMealsSummary(
    meals: List<MealEntry>,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Today's Meals",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${meals.size} items",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            meals.groupBy { it.mealType }.forEach { (mealType, mealItems) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = mealType.displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${mealItems.sumOf { it.totalCalories }} kcal",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

private fun getGreeting(): String {
    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    return when {
        hour < 12 -> "Good Morning"
        hour < 17 -> "Good Afternoon"
        else -> "Good Evening"
    }
}
