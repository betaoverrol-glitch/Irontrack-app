package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.IronTrackDatabase
import com.example.data.local.entity.Exercise
import com.example.data.local.entity.FoodEntry
import com.example.data.local.entity.FoodItem
import com.example.data.local.entity.UserProfile
import com.example.data.repository.IronTrackRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: IronTrackDatabase
    private lateinit var repo: IronTrackRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, IronTrackDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = IronTrackRepository(db, context)
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun `app name matches IronTrack`() {
        val appName = context.getString(R.string.app_name)
        assertEquals("IronTrack", appName)
    }

    @Test
    fun `room database seeds foods exercises and persists user records`() = runBlocking {
        repo.ensureSeeded()
        val foods = repo.foodItemsFlow.first()
        val exercises = repo.exercisesFlow.first()
        assertTrue(foods.any { it.name.contains("Injera") })
        assertTrue(foods.any { it.name.contains("Shiro") })
        assertTrue(exercises.any { it.name == "Bench Press" })

        repo.saveProfile(UserProfile(fullName = "Abebe", currentWeightKg = 72.0, onboardingCompleted = true), syncWeightEntry = true)
        val savedProfile = repo.profileFlow.first()
        assertEquals("Abebe", savedProfile?.fullName)

        repo.logFoodEntry(
            FoodEntry(
                dateKey = "2026-12-14",
                mealType = "LUNCH",
                foodName = "Injera & Shiro",
                servingSizeGrams = 100.0,
                quantityAmount = 200.0,
                calories = 276,
                proteinGrams = 10.7,
                carbsGrams = 42.5,
                fatGrams = 6.5
            )
        )
        val entries = repo.observeFoodEntriesForDate("2026-12-14").first()
        assertEquals(1, entries.size)
        assertEquals(276, entries.first().calories)

        val backupFile = repo.createLocalBackupJson()
        assertTrue(backupFile.exists())
        val restored = repo.restoreFromBackupJson(backupFile.readText())
        assertTrue(restored)
        assertEquals("Abebe", repo.profileFlow.first()?.fullName)
    }

    @Test
    fun `workout and food drawables and custom imagePath persist cleanly`() = runBlocking {
        assertTrue(R.drawable.img_workout_banner != 0)
        assertTrue(R.drawable.img_food_ethiopian != 0)
        assertTrue(R.drawable.img_food_healthy != 0)

        repo.upsertFoodItem(
            FoodItem(
                name = "Custom Protein Bowl",
                category = "Custom",
                servingSizeGrams = 100.0,
                servingLabel = "100 g",
                caloriesPerServing = 220.0,
                proteinPerServing = 24.0,
                carbsPerServing = 18.0,
                fatPerServing = 6.0,
                isCustom = true,
                isReferenceEstimate = false,
                imagePath = "/data/local/custom_food.jpg"
            )
        )
        repo.upsertExercise(
            Exercise(
                name = "Custom Dumbbell Press",
                category = "Chest",
                targetMuscle = "Chest",
                equipment = "Dumbbells",
                instructions = "Controlled eccentric.",
                defaultSets = 3,
                defaultReps = 10,
                defaultWeightKg = 22.5,
                defaultRestSeconds = 90,
                isCustom = true,
                imagePath = "/data/local/custom_workout.jpg"
            )
        )

        val savedFood = repo.foodItemsFlow.first().first { it.name == "Custom Protein Bowl" }
        val savedEx = repo.exercisesFlow.first().first { it.name == "Custom Dumbbell Press" }
        assertEquals("/data/local/custom_food.jpg", savedFood.imagePath)
        assertEquals("/data/local/custom_workout.jpg", savedEx.imagePath)
    }
}
