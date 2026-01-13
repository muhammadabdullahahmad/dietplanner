package com.example.dietplannner.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import com.example.dietplannner.data.DayOfWeek
import com.example.dietplannner.data.FamilyMember
import com.example.dietplannner.data.MealType
import com.example.dietplannner.data.WeeklyPlan
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class MealMode {
    LIBRARY,  // Use ready meal ideas
    CUSTOM    // Type your own meals
}

class DietPlannerViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("diet_planner", Context.MODE_PRIVATE)
    private val gson = Gson()

    private val _familyMembers = MutableStateFlow<List<FamilyMember>>(emptyList())
    val familyMembers: StateFlow<List<FamilyMember>> = _familyMembers.asStateFlow()

    private val _weeklyPlan = MutableStateFlow(WeeklyPlan())
    val weeklyPlan: StateFlow<WeeklyPlan> = _weeklyPlan.asStateFlow()

    private val _mealMode = MutableStateFlow<MealMode?>(null)
    val mealMode: StateFlow<MealMode?> = _mealMode.asStateFlow()

    private val _isFirstLaunch = MutableStateFlow(true)
    val isFirstLaunch: StateFlow<Boolean> = _isFirstLaunch.asStateFlow()

    init {
        loadData()
    }

    fun setMealMode(mode: MealMode) {
        _mealMode.value = mode
        _isFirstLaunch.value = false
        prefs.edit().putString("meal_mode", mode.name).apply()
    }

    fun addFamilyMember(name: String, dietaryPreference: String) {
        if (name.isBlank()) return
        val member = FamilyMember(name = name.trim(), dietaryPreference = dietaryPreference.trim())
        _familyMembers.value = _familyMembers.value + member
        saveData()
    }

    fun removeFamilyMember(memberId: String) {
        _familyMembers.value = _familyMembers.value.filter { it.id != memberId }
        saveData()
    }

    fun setMeal(day: DayOfWeek, mealType: MealType, mealName: String) {
        _weeklyPlan.value = _weeklyPlan.value.setMeal(day, mealType, mealName)
        saveData()
    }

    fun getMeal(day: DayOfWeek, mealType: MealType): String {
        return _weeklyPlan.value.getMeal(day, mealType)
    }

    fun clearWeek() {
        _weeklyPlan.value = WeeklyPlan()
        saveData()
    }

    private fun saveData() {
        prefs.edit().apply {
            putString("family_members", gson.toJson(_familyMembers.value))
            putString("weekly_plan", gson.toJson(_weeklyPlan.value.meals.map {
                "${it.key.first.name}|${it.key.second.name}" to it.value
            }.toMap()))
            apply()
        }
    }

    private fun loadData() {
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
                    val mealType = MealType.valueOf(parts[1])
                    (day to mealType) to value
                } else null
            }.toMap()
            _weeklyPlan.value = WeeklyPlan(meals)
        }
    }
}
