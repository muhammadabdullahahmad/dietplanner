package com.example.dietplannner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.dietplannner.data.DayOfWeek
import com.example.dietplannner.data.MealType
import com.example.dietplannner.data.entities.MealType as NewMealType
import com.example.dietplannner.ui.components.BottomNavBar
import com.example.dietplannner.ui.components.bottomNavItems
import com.example.dietplannner.ui.screens.AddMealScreen
import com.example.dietplannner.ui.screens.DashboardScreen
import com.example.dietplannner.ui.screens.FamilyScreen
import com.example.dietplannner.ui.screens.HomeScreen
import com.example.dietplannner.ui.screens.AddFoodScreen
import com.example.dietplannner.ui.screens.ProfileScreen
import com.example.dietplannner.ui.screens.ProgressScreen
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

                // Legacy state
                val weeklyPlan by viewModel.weeklyPlan.collectAsState()
                val familyMembers by viewModel.familyMembers.collectAsState()

                // New state
                val userProfile by viewModel.userProfile.collectAsState()
                val nutritionTargets by viewModel.nutritionTargets.collectAsState()
                val dailyNutrition by viewModel.dailyNutrition.collectAsState()
                val waterIntake by viewModel.waterIntake.collectAsState()
                val todayMeals by viewModel.todayMeals.collectAsState()
                val allFoods by viewModel.allFoods.collectAsState()
                val weightHistory by viewModel.weightHistory.collectAsState()

                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                // Determine if we should show bottom nav
                val showBottomNav = currentRoute in bottomNavItems.map { it.route }

                Scaffold(
                    bottomBar = {
                        if (showBottomNav) {
                            BottomNavBar(
                                currentRoute = currentRoute,
                                onNavigate = { route ->
                                    navController.navigate(route) {
                                        popUpTo(navController.graph.startDestinationId) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                    }
                ) { padding ->
                    NavHost(
                        navController = navController,
                        startDestination = "dashboard",
                        modifier = Modifier.padding(padding)
                    ) {
                        // Dashboard (new home with nutrition tracking)
                        composable("dashboard") {
                            DashboardScreen(
                                userProfile = userProfile,
                                dailyNutrition = dailyNutrition,
                                waterIntake = waterIntake,
                                todayMeals = todayMeals,
                                onIncrementWater = { viewModel.incrementWater() },
                                onDecrementWater = { viewModel.decrementWater() },
                                onAddMeal = { mealType ->
                                    navController.navigate("add_food/${mealType.name}")
                                },
                                onNavigateToProfile = {
                                    navController.navigate("profile")
                                },
                                onNavigateToMealLog = {
                                    navController.navigate("meal_plan")
                                }
                            )
                        }

                        // Meal Plan (legacy weekly planner)
                        composable("meal_plan") {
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

                        // Progress Screen (placeholder for now)
                        composable("progress") {
                            ProgressScreen(
                                userProfile = userProfile,
                                nutritionTargets = nutritionTargets,
                                weightHistory = weightHistory,
                                onLogWeight = { weight ->
                                    viewModel.logWeight(weight)
                                },
                                onNavigateToProfile = {
                                    navController.navigate("profile")
                                }
                            )
                        }

                        // Profile Screen
                        composable("profile") {
                            ProfileScreen(
                                userProfile = userProfile,
                                nutritionTargets = nutritionTargets,
                                onSaveProfile = { profile ->
                                    viewModel.updateUserProfile(profile)
                                },
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        // Add Food Screen (new nutrition-based)
                        composable(
                            route = "add_food/{mealType}",
                            arguments = listOf(navArgument("mealType") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val mealTypeName = backStackEntry.arguments?.getString("mealType") ?: "BREAKFAST"
                            val mealType = NewMealType.valueOf(mealTypeName)

                            AddFoodScreen(
                                mealType = mealType,
                                foods = allFoods,
                                onAddFood = { food, servings ->
                                    viewModel.addMealEntry(mealType, food, servings)
                                    navController.popBackStack()
                                },
                                onNavigateBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        // Legacy Add Meal Screen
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

                        // Family Screen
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
}
