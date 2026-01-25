package com.example.dietplannner.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.dietplannner.data.entities.ActivityLevel
import com.example.dietplannner.data.entities.DietPreference
import com.example.dietplannner.data.entities.Gender
import com.example.dietplannner.data.entities.UserProfile
import com.example.dietplannner.data.entities.WeightLossType
import com.example.dietplannner.util.BMICategory
import com.example.dietplannner.util.NutritionCalculator
import com.example.dietplannner.util.NutritionTargets

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    userProfile: UserProfile?,
    nutritionTargets: NutritionTargets?,
    onSaveProfile: (UserProfile) -> Unit,
    onNavigateBack: () -> Unit
) {
    var name by remember(userProfile) { mutableStateOf(userProfile?.name ?: "") }
    var age by remember(userProfile) { mutableStateOf(userProfile?.age?.toString() ?: "25") }
    var gender by remember(userProfile) { mutableStateOf(userProfile?.gender ?: Gender.MALE) }
    var heightCm by remember(userProfile) { mutableStateOf(userProfile?.heightCm?.toString() ?: "170") }
    var weightKg by remember(userProfile) { mutableStateOf(userProfile?.weightKg?.toString() ?: "70") }
    var goalWeightKg by remember(userProfile) { mutableStateOf(userProfile?.goalWeightKg?.toString() ?: "65") }
    var activityLevel by remember(userProfile) { mutableStateOf(userProfile?.activityLevel ?: ActivityLevel.MODERATE) }
    var weightLossType by remember(userProfile) { mutableStateOf(userProfile?.weightLossType ?: WeightLossType.BALANCED_WEIGHT_LOSS) }
    var dietPreference by remember(userProfile) { mutableStateOf(userProfile?.dietPreference ?: DietPreference.PAKISTANI_FOOD) }

    var showActivityDropdown by remember { mutableStateOf(false) }
    var showWeightLossTypeDropdown by remember { mutableStateOf(false) }
    var showDietPreferenceDropdown by remember { mutableStateOf(false) }

    // Calculate preview targets
    val previewProfile = remember(name, age, gender, heightCm, weightKg, activityLevel, weightLossType, dietPreference) {
        try {
            UserProfile(
                name = name,
                age = age.toIntOrNull() ?: 25,
                gender = gender,
                heightCm = heightCm.toFloatOrNull() ?: 170f,
                weightKg = weightKg.toFloatOrNull() ?: 70f,
                goalWeightKg = goalWeightKg.toFloatOrNull() ?: 65f,
                activityLevel = activityLevel,
                weightLossType = weightLossType,
                dietPreference = dietPreference,
                onboardingCompleted = userProfile?.onboardingCompleted ?: true
            )
        } catch (e: Exception) {
            null
        }
    }

    val calculatedTargets = remember(previewProfile) {
        previewProfile?.let { NutritionCalculator.calculateTargetsFromProfile(it) }
    }

    val bmi = remember(previewProfile) {
        previewProfile?.let { NutritionCalculator.calculateBMI(it.weightKg, it.heightCm) }
    }

    val bmiCategory = remember(bmi) {
        bmi?.let { NutritionCalculator.getBMICategory(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile & Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            previewProfile?.let { onSaveProfile(it) }
                            onNavigateBack()
                        }
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Save")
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
            // Personal Info Section
            item {
                SectionCard(title = "Personal Information") {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = age,
                            onValueChange = { age = it.filter { c -> c.isDigit() } },
                            label = { Text("Age") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            suffix = { Text("years") }
                        )

                        // Gender Selection
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Gender",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = gender == Gender.MALE,
                                    onClick = { gender = Gender.MALE },
                                    label = { Text("Male") },
                                    modifier = Modifier.weight(1f)
                                )
                                FilterChip(
                                    selected = gender == Gender.FEMALE,
                                    onClick = { gender = Gender.FEMALE },
                                    label = { Text("Female") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Body Measurements Section
            item {
                SectionCard(title = "Body Measurements") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = heightCm,
                            onValueChange = { heightCm = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("Height") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            suffix = { Text("cm") }
                        )

                        OutlinedTextField(
                            value = weightKg,
                            onValueChange = { weightKg = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("Weight") },
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            suffix = { Text("kg") }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = goalWeightKg,
                        onValueChange = { goalWeightKg = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Goal Weight") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        suffix = { Text("kg") }
                    )

                    // BMI Display
                    if (bmi != null && bmiCategory != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        BMICard(bmi = bmi, category = bmiCategory)
                    }
                }
            }

            // Activity & Goals Section
            item {
                SectionCard(title = "Activity & Goals") {
                    // Activity Level
                    ExposedDropdownMenuBox(
                        expanded = showActivityDropdown,
                        onExpandedChange = { showActivityDropdown = it }
                    ) {
                        OutlinedTextField(
                            value = activityLevel.displayName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Activity Level") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showActivityDropdown) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = showActivityDropdown,
                            onDismissRequest = { showActivityDropdown = false }
                        ) {
                            ActivityLevel.entries.forEach { level ->
                                DropdownMenuItem(
                                    text = { Text(level.displayName) },
                                    onClick = {
                                        activityLevel = level
                                        showActivityDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Weight Loss Type
                    ExposedDropdownMenuBox(
                        expanded = showWeightLossTypeDropdown,
                        onExpandedChange = { showWeightLossTypeDropdown = it }
                    ) {
                        OutlinedTextField(
                            value = weightLossType.displayName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Weight Loss Approach") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showWeightLossTypeDropdown) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = showWeightLossTypeDropdown,
                            onDismissRequest = { showWeightLossTypeDropdown = false }
                        ) {
                            WeightLossType.entries.forEach { type ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(type.displayName)
                                            Text(
                                                text = type.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    },
                                    onClick = {
                                        weightLossType = type
                                        showWeightLossTypeDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Diet Preference
                    ExposedDropdownMenuBox(
                        expanded = showDietPreferenceDropdown,
                        onExpandedChange = { showDietPreferenceDropdown = it }
                    ) {
                        OutlinedTextField(
                            value = dietPreference.displayName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Diet Preference") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showDietPreferenceDropdown) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = showDietPreferenceDropdown,
                            onDismissRequest = { showDietPreferenceDropdown = false }
                        ) {
                            DietPreference.entries.forEach { pref ->
                                DropdownMenuItem(
                                    text = { Text(pref.displayName) },
                                    onClick = {
                                        dietPreference = pref
                                        showDietPreferenceDropdown = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Calculated Targets Preview
            item {
                calculatedTargets?.let { targets ->
                    CalculatedTargetsCard(targets = targets)
                }
            }

            // Save Button
            item {
                Button(
                    onClick = {
                        previewProfile?.let { onSaveProfile(it) }
                        onNavigateBack()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save Profile", modifier = Modifier.padding(vertical = 8.dp))
                }
            }
        }
    }
}

@Composable
fun SectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
fun BMICard(bmi: Float, category: BMICategory) {
    val color = when (category) {
        BMICategory.UNDERWEIGHT -> MaterialTheme.colorScheme.tertiary
        BMICategory.NORMAL -> MaterialTheme.colorScheme.primary
        BMICategory.OVERWEIGHT -> MaterialTheme.colorScheme.secondary
        BMICategory.OBESE -> MaterialTheme.colorScheme.error
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.1f)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "BMI",
                    style = MaterialTheme.typography.labelMedium,
                    color = color
                )
                Text(
                    text = "%.1f".format(bmi),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = color.copy(alpha = 0.2f)
            ) {
                Text(
                    text = category.displayName,
                    style = MaterialTheme.typography.labelMedium,
                    color = color,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun CalculatedTargetsCard(targets: NutritionTargets) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Your Daily Targets",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                TargetItem(label = "Calories", value = "${targets.dailyCalories}", unit = "kcal")
                TargetItem(label = "Protein", value = "${targets.protein}", unit = "g")
                TargetItem(label = "Carbs", value = "${targets.carbs}", unit = "g")
                TargetItem(label = "Fat", value = "${targets.fat}", unit = "g")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "BMR: ${targets.bmr} kcal",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
                Text(
                    text = "TDEE: ${targets.tdee} kcal",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
fun TargetItem(label: String, value: String, unit: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Text(
            text = unit,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
        )
    }
}
