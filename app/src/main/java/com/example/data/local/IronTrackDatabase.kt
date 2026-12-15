package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.BodyTrackingDao
import com.example.data.local.dao.NutritionDao
import com.example.data.local.dao.UserProfileDao
import com.example.data.local.dao.UserSettingsDao
import com.example.data.local.dao.WorkoutDao
import com.example.data.local.entity.BodyMeasurement
import com.example.data.local.entity.Exercise
import com.example.data.local.entity.FitnessGoal
import com.example.data.local.entity.FoodEntry
import com.example.data.local.entity.FoodItem
import com.example.data.local.entity.Meal
import com.example.data.local.entity.ProgressPhoto
import com.example.data.local.entity.SleepEntry
import com.example.data.local.entity.UserProfile
import com.example.data.local.entity.UserSettings
import com.example.data.local.entity.WaterEntry
import com.example.data.local.entity.WeightEntry
import com.example.data.local.entity.Workout
import com.example.data.local.entity.WorkoutCategory
import com.example.data.local.entity.WorkoutExercise
import com.example.data.local.entity.WorkoutSet

@Database(
    entities = [
        UserProfile::class,
        FoodItem::class,
        FoodEntry::class,
        Meal::class,
        Exercise::class,
        Workout::class,
        WorkoutExercise::class,
        WorkoutSet::class,
        WorkoutCategory::class,
        BodyMeasurement::class,
        WeightEntry::class,
        WaterEntry::class,
        SleepEntry::class,
        FitnessGoal::class,
        ProgressPhoto::class,
        UserSettings::class
    ],
    version = 2,
    exportSchema = false
)
abstract class IronTrackDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun userSettingsDao(): UserSettingsDao
    abstract fun nutritionDao(): NutritionDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun bodyTrackingDao(): BodyTrackingDao

    companion object {
        @Volatile
        private var INSTANCE: IronTrackDatabase? = null

        private val MIGRATION_1_2 = object : androidx.room.migration.Migration(1, 2) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE food_items ADD COLUMN imagePath TEXT")
                db.execSQL("ALTER TABLE food_entries ADD COLUMN imagePath TEXT")
                db.execSQL("ALTER TABLE exercises ADD COLUMN imagePath TEXT")
            }
        }

        fun getInstance(context: Context): IronTrackDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    IronTrackDatabase::class.java,
                    "irontrack_offline.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration(false)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
