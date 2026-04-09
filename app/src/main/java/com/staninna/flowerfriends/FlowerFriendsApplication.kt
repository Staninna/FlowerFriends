package com.staninna.flowerfriends

import android.app.Application
import androidx.room.Room
import com.staninna.flowerfriends.data.local.AppDatabase

class FlowerFriendsApplication : Application() {
    val database: AppDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "flower-friends.db",
        ).fallbackToDestructiveMigration(dropAllTables = true).build()
    }
}
