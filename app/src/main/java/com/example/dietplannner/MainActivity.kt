package com.example.dietplannner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.dietplannner.data.DayOfWeek
import com.example.dietplannner.data.MealType
import com.example.dietplannner.ui.screens.AddMealScreen
import com.example.dietplannner.ui.screens.FamilyScreen
import com.example.dietplannner.ui.screens.HomeScreen
import com.example.dietplannner.ui.theme.DietPlannnerTheme
import com.example.dietplannner.viewmodel.DietPlannerViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DietPlannnerTheme {
                val navController = rememberNavController()
                val viewModel: DietPlannerViewModel = viewModel()

                val weeklyPlan by viewModel.weeklyPlan.collectAsState()
                val familyMembers by viewModel.familyMembers.collectAsState()

                NavHost(
                    navController = navController,
                    startDestination = "home"
                ) {
                    composable("home") {
                        HomeScreen(
                            weeklyPlan = weeklyPlan,
                            familyMembers = familyMembers,
                            onMealClick = { day, mealType ->
                                navController.navigate("addMeal/${day.name}/${mealType.name}")
                            },
                            onClearWeek = {
                                viewModel.clearWeek()
                            },
                            onNavigateToFamily = {
                                navController.navigate("family")
                            }
                        )
                    }
                    composable("addMeal/{day}/{mealType}") { backStackEntry ->
                        val dayName = backStackEntry.arguments?.getString("day") ?: "MONDAY"
                        val mealTypeName = backStackEntry.arguments?.getString("mealType") ?: "BREAKFAST"
                        val day = DayOfWeek.valueOf(dayName)
                        val mealType = MealType.valueOf(mealTypeName)
                        val currentMeal = weeklyPlan.getMeal(day, mealType)

                        AddMealScreen(
                            day = day,
                            mealType = mealType,
                            currentMeal = currentMeal,
                            onSave = { meal ->
                                viewModel.setMeal(day, mealType, meal)
                                navController.popBackStack()
                            },
                            onRemove = {
                                viewModel.setMeal(day, mealType, "")
                                navController.popBackStack()
                            },
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                    composable("family") {
                        FamilyScreen(
                            familyMembers = familyMembers,
                            onAddMember = { name, preference ->
                                viewModel.addFamilyMember(name, preference)
                            },
                            onRemoveMember = { memberId ->
                                viewModel.removeFamilyMember(memberId)
                            },
                            onNavigateBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
}
