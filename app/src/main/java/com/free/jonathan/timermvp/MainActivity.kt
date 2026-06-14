package com.free.jonathan.timermvp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.room.Room
import com.free.jonathan.timermvp.data.database.AppDatabase
import com.free.jonathan.timermvp.data.entity.MvpEntity
import com.free.jonathan.timermvp.data.repository.MvpRepository
import com.free.jonathan.timermvp.navigation.AppNavHost
import com.free.jonathan.timermvp.ui.MvpViewModel
import com.free.jonathan.timermvp.ui.theme.TimerMVPTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.io.InputStreamReader

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }

        val database =
            Room.databaseBuilder(
                applicationContext,
                AppDatabase::class.java,
                "mvp_database"
            ).fallbackToDestructiveMigration(true).build()

        // Popula o banco a partir do JSON se necessário
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val inputStream = assets.open("mvps.json")
                val reader = InputStreamReader(inputStream)
                val jsonString = reader.readText()
                val initialMvps = Json.decodeFromString<List<MvpEntity>>(jsonString)
                
                val dao = database.mvpDao()
                initialMvps.forEach { dao.insert(it) }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        val repository =
            MvpRepository(
                database.mvpDao()
            )

        val viewModel =
            MvpViewModel(
                repository
            )

        setContent {
            TimerMVPTheme {
                AppNavHost(
                    viewModel = viewModel
                )
            }
        }
    }
}
