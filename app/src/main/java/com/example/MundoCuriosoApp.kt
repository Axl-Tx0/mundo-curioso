package com.example

import android.app.Application
import androidx.room.Room
import com.example.data.MundoCuriosoRepository
import com.example.data.local.AppDatabase
import com.example.data.local.LocalCredentialStore
import com.example.data.local.PreferencesStore
import com.example.notifications.NotificationScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class MundoCuriosoApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: AppDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "mundo_curioso.db"
        ).build()
    }

    private val julietDatabase: AppDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "mundo_curioso_juliet.db"
        ).build()
    }

    val preferencesStore: PreferencesStore by lazy {
        PreferencesStore(applicationContext)
    }

    val credentialStore: LocalCredentialStore by lazy {
        LocalCredentialStore(applicationContext)
    }

    val repository: MundoCuriosoRepository by lazy {
        MundoCuriosoRepository(database, preferencesStore)
    }

    private val julietRepository: MundoCuriosoRepository by lazy {
        MundoCuriosoRepository(julietDatabase, preferencesStore)
    }

    fun repositoryForProfile(profileId: String): MundoCuriosoRepository =
        if (profileId == "juliet") julietRepository else repository

    override fun onCreate() {
        super.onCreate()
        NotificationScheduler.ensureChannels(this)
        appScope.launch {
            preferencesStore.ensureInitialized()
        }
    }
}
