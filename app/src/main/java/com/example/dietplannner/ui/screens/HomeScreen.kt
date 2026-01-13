package com.example.dietplannner.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.dietplannner.data.DayOfWeek
import com.example.dietplannner.data.FamilyMember
import com.example.dietplannner.data.MealType
import com.example.dietplannner.data.WeeklyPlan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    weeklyPlan: WeeklyPlan,
    familyMembers: List<FamilyMember>,
    onMealClick: (DayOfWeek, MealType) -> Unit,
    onClearWeek: () -> Unit,
    onNavigateToFamily: () -> Unit
) {
    var showClearDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Meal Plan") },
                actions = {
                    IconButton(onClick = { showClearDialog = true }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Start Fresh")
                    }
                    IconButton(onClick = onNavigateToFamily) {
                        Icon(Icons.Default.Person, contentDescription = "My Family")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            // Show family members at top
            if (familyMembers.isNotEmpty()) {
                item {
                    FamilyInfoCard(
                        familyMembers = familyMembers,
                        onNavigateToFamily = onNavigateToFamily
                    )
                }
            }

            // Weekly meal plan
            items(DayOfWeek.entries) { day ->
                DayCard(
                    day = day,
                    weeklyPlan = weeklyPlan,
                    onMealClick = { mealType ->
                        onMealClick(day, mealType)
                    }
                )
            }
        }
    }

    // Clear week dialog
    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Start Fresh?") },
            text = { Text("This will remove all meals from your plan. Are you sure?") },
            confirmButton = {
                TextButton(onClick = {
                    onClearWeek()
                    showClearDialog = false
                }) {
                    Text("Yes, Clear All", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("No, Keep It")
                }
            }
        )
    }
}

@Composable
fun FamilyInfoCard(
    familyMembers: List<FamilyMember>,
    onNavigateToFamily: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onNavigateToFamily),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "Cooking for ${familyMembers.size} ${if (familyMembers.size == 1) "person" else "people"}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(familyMembers) { member ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = member.name,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                            if (member.dietaryPreference.isNotEmpty()) {
                                Text(
                                    text = member.dietaryPreference,
                                    style = MaterialTheme.typography.labelSmall,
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
fun DayCard(
    day: DayOfWeek,
    weeklyPlan: WeeklyPlan,
    onMealClick: (MealType) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = day.displayName(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MealType.entries.forEach { mealType ->
                    MealSlot(
                        modifier = Modifier.weight(1f),
                        mealType = mealType,
                        mealName = weeklyPlan.getMeal(day, mealType),
                        onClick = { onMealClick(mealType) }
                    )
                }
            }
        }
    }
}

@Composable
fun MealSlot(
    modifier: Modifier = Modifier,
    mealType: MealType,
    mealName: String,
    onClick: () -> Unit
) {
    val (backgroundColor, label) = when (mealType) {
        MealType.BREAKFAST -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) to "Morning"
        MealType.LUNCH -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f) to "Afternoon"
        MealType.DINNER -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f) to "Evening"
    }

    Column(
        modifier = modifier
            .background(backgroundColor, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = mealName.ifEmpty { "+ Add" },
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            fontWeight = if (mealName.isEmpty()) FontWeight.Normal else FontWeight.Medium,
            color = if (mealName.isEmpty())
                MaterialTheme.colorScheme.primary
            else
                MaterialTheme.colorScheme.onSurface
        )
    }
}
