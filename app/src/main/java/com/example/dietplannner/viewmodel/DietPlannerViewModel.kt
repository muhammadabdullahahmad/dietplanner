package com.example.dietplannner.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dietplannner.data.DayOfWeek
import com.example.dietplannner.data.DietPlannerDatabase
import com.example.dietplannner.data.FamilyMember
import com.example.dietplannner.data.MealType as LegacyMealType
import com.example.dietplannner.data.WeeklyPlan
import com.example.dietplannner.data.dao.DailyNutritionSummary
import com.example.dietplannner.data.entities.FamilyMemberEntity
import com.example.dietplannner.data.entities.FoodCategory
import com.example.dietplannner.data.entities.FoodItem
import com.example.dietplannner.data.entities.MealEntry
import com.example.dietplannner.data.entities.MealType
import com.example.dietplannner.data.entities.UserProfile
import com.example.dietplannner.data.entities.WaterIntake
import com.example.dietplannner.data.entities.WeightLog
import com.example.dietplannner.data.repository.DietRepository
import com.example.dietplannner.util.DateUtils
import com.example.dietplannner.util.NutritionCalculator
import com.example.dietplannner.util.NutritionTargets
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MealMode {
    LIBRARY,
    CUSTOM
}

class DietPlannerViewModel(application: Application) : AndroidViewModel(application) {

    private val database = DietPlannerDatabase.getDatabase(application)
    private val repository = DietRepository(database)

    // Legacy SharedPreferences for backward compatibility
    private val prefs = application.getSharedPreferences("diet_planner", Context.MODE_PRIVATE)
    private val gson = Gson()

    // === Legacy State (keeping for backward compatibility) ===
    private val _familyMembers = MutableStateFlow<List<FamilyMember>>(emptyList())
    val familyMembers: StateFlow<List<FamilyMember>> = _familyMembers.asStateFlow()

    private val _weeklyPlan = MutableStateFlow(WeeklyPlan())
    val weeklyPlan: StateFlow<WeeklyPlan> = _weeklyPlan.asStateFlow()

    private val _mealMode = MutableStateFlow<MealMode?>(null)
    val mealMode: StateFlow<MealMode?> = _mealMode.asStateFlow()

    private val _isFirstLaunch = MutableStateFlow(true)
    val isFirstLaunch: StateFlow<Boolean> = _isFirstLaunch.asStateFlow()

    // === New State for Nutrition Tracking ===
    private val _selectedDate = MutableStateFlow(DateUtils.todayString())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<FoodCategory?>(null)
    val selectedCategory: StateFlow<FoodCategory?> = _selectedCategory.asStateFlow()

    // User Profile from Room
    val userProfile = repository.getUserProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Nutrition targets calculated from profile
    private val _nutritionTargets = MutableStateFlow<NutritionTargets?>(null)
    val nutritionTargets: StateFlow<NutritionTargets?> = _nutritionTargets.asStateFlow()

    // Today's meals from Room
    val todayMeals = repository.getMealsForDate(DateUtils.todayString())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Daily nutrition summary
    val dailyNutrition = repository.getDailyNutrition(DateUtils.todayString())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Water intake for today
    val waterIntake = repository.getWaterIntake(DateUtils.todayString())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // All foods
    val allFoods = repository.getAllFoods()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Food search results
    val searchResults = repository.searchFoods("")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Recently used foods
    val recentFoods = repository.getRecentlyUsedFoods(10)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Favorite foods
    val favoriteFoods = repository.getFavoriteFoods()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Weight history
    val weightHistory = repository.getRecentWeightLogs(30)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Latest weight
    val latestWeight = repository.getLatestWeight()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Family members from Room
    val familyMembersDb = repository.getAllFamilyMembers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        loadLegacyData()
        initializeToday()
        observeProfileChanges()
    }

    private fun initializeToday() {
        viewModelScope.launch {
            repository.initializeWaterIntake(DateUtils.todayString())
        }
    }

    private fun observeProfileChanges() {
        viewModelScope.launch {
            userProfile.collect { profile ->
                profile?.let {
                    _nutritionTargets.value = NutritionCalculator.calculateTargetsFromProfile(it)
                }
            }
        }
    }

    // === User Profile Methods ===
    fun updateUserProfile(profile: UserProfile) {
        viewModelScope.launch {
            val targets = NutritionCalculator.calculateTargetsFromProfile(profile)
            val updatedProfile = profile.copy(
                dailyCalorieTarget = targets.dailyCalories,
                dailyProteinTarget = targets.protein,
                dailyCarbsTarget = targets.carbs,
                dailyFatTarget = targets.fat
            )
            repository.updateUserProfile(updatedProfile)
        }
    }

    // === Water Intake Methods ===
    fun incrementWater() {
        viewModelScope.launch {
            repository.incrementWater(DateUtils.todayString())
        }
    }

    fun decrementWater() {
        viewModelScope.launch {
            repository.decrementWater(DateUtils.todayString())
        }
    }

    // === Meal Entry Methods ===
    fun addMealEntry(
        mealType: MealType,
        food: FoodItem,
        servingCount: Float = 1f,
        date: String = DateUtils.todayString()
    ) {
        viewModelScope.launch {
            val entry = repository.createMealEntry(date, mealType, food, servingCount)
            repository.addMealEntry(entry)
        }
    }

    fun deleteMealEntry(meal: MealEntry) {
        viewModelScope.launch {
            repository.deleteMealEntry(meal)
        }
    }

    fun getMealsForDate(date: String) = repository.getMealsForDate(date)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun getDailyNutritionForDate(date: String) = repository.getDailyNutrition(date)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // === Food Methods ===
    fun searchFoods(query: String) {
        _searchQuery.value = query
    }

    fun getFoodsByCategory(category: FoodCategory) = repository.getFoodsByCategory(category)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    suspend fun getFoodById(id: Long): FoodItem? = repository.getFoodById(id)

    fun addCustomFood(food: FoodItem) {
        viewModelScope.launch {
            repository.addCustomFood(food)
        }
    }

    fun toggleFoodFavorite(foodId: Long, isFavorite: Boolean) {
        viewModelScope.launch {
            repository.toggleFoodFavorite(foodId, isFavorite)
        }
    }

    // === Weight Log Methods ===
    fun logWeight(weightKg: Float, notes: String = "") {
        viewModelScope.launch {
            val log = WeightLog(
                date = DateUtils.todayString(),
                weightKg = weightKg,
                notes = notes
            )
            repository.addWeightLog(log)

            // Also update user profile weight
            userProfile.value?.let { profile ->
                repository.updateUserProfile(profile.copy(weightKg = weightKg))
            }
        }
    }

    fun deleteWeightLog(id: Long) {
        viewModelScope.launch {
            repository.deleteWeightLog(id)
        }
    }

    // === Family Member Methods (Room) ===
    fun addFamilyMemberDb(name: String, age: Int, dietaryPreference: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val member = FamilyMemberEntity(
                name = name.trim(),
                age = age,
                dietaryPreference = dietaryPreference.trim()
            )
            repository.addFamilyMember(member)
        }
    }

    fun deleteFamilyMemberDb(id: Long) {
        viewModelScope.launch {
            repository.deleteFamilyMember(id)
        }
    }

    // === Date Selection ===
    fun setSelectedDate(date: String) {
        _selectedDate.value = date
    }

    // === Analytics Methods ===
    fun getNutritionForWeek() = repository.getNutritionForDateRange(
        DateUtils.lastNDaysRange(7).first,
        DateUtils.lastNDaysRange(7).second
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    suspend fun getAverageCaloriesForWeek(): Float? {
        val (start, end) = DateUtils.lastNDaysRange(7)
        return repository.getAverageDailyCalories(start, end)
    }

    // === Legacy Methods (kept for backward compatibility) ===
    fun setMealMode(mode: MealMode) {
        _mealMode.value = mode
        _isFirstLaunch.value = false
        prefs.edit().putString("meal_mode", mode.name).apply()
    }

    fun addFamilyMember(name: String, dietaryPreference: String) {
        if (name.isBlank()) return
        val member = FamilyMember(name = name.trim(), dietaryPreference = dietaryPreference.trim())
        _familyMembers.value = _familyMembers.value + member
        saveLegacyData()
    }

    fun removeFamilyMember(memberId: String) {
        _familyMembers.value = _familyMembers.value.filter { it.id != memberId }
        saveLegacyData()
    }

    fun setMeal(day: DayOfWeek, mealType: LegacyMealType, mealName: String) {
        _weeklyPlan.value = _weeklyPlan.value.setMeal(day, mealType, mealName)
        saveLegacyData()
    }

    fun getMeal(day: DayOfWeek, mealType: LegacyMealType): String {
        return _weeklyPlan.value.getMeal(day, mealType)
    }

    fun clearWeek() {
        _weeklyPlan.value = WeeklyPlan()
        saveLegacyData()
    }

    private fun saveLegacyData() {
        prefs.edit().apply {
            putString("family_members", gson.toJson(_familyMembers.value))
            putString("weekly_plan", gson.toJson(_weeklyPlan.value.meals.map {
                "${it.key.first.name}|${it.key.second.name}" to it.value
            }.toMap()))
            apply()
        }
    }

    private fun loadLegacyData() {
        // Load meal mode
        val savedMode = prefs.getString("meal_mode", null)
        if (savedMode != null) {
            _mealMode.value = MealMode.valueOf(savedMode)
            _isFirstLaunch.value = false
        } else {
            _isFirstLaunch.value = true
        }

        // Load family members
        val membersJson = prefs.getString("family_members", null)
        if (membersJson != null) {
            val type = object : TypeToken<List<FamilyMember>>() {}.type
            _familyMembers.value = gson.fromJson(membersJson, type) ?: emptyList()
        }

        // Load weekly plan
        val planJson = prefs.getString("weekly_plan", null)
        if (planJson != null) {
            val type = object : TypeToken<Map<String, String>>() {}.type
            val savedMeals: Map<String, String> = gson.fromJson(planJson, type) ?: emptyMap()
            val meals = savedMeals.mapNotNull { (key, value) ->
                val parts = key.split("|")
                if (parts.size == 2) {
                    val day = DayOfWeek.valueOf(parts[0])
                    val mealType = LegacyMealType.valueOf(parts[1])
                    (day to mealType) to value
                } else null
            }.toMap()
            _weeklyPlan.value = WeeklyPlan(meals)
        }
    }
}
