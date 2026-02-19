package com.qnetexam.qnetexan

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.qnetexam.qnetexan.data.DatabaseProvider
import com.qnetexam.qnetexan.data.repository.QuestionRepository
import com.qnetexam.qnetexan.ui.navigation.AppNavigation
import com.qnetexam.qnetexan.ui.theme.ExamPracticeTheme
import com.qnetexam.qnetexan.util.InterstitialAdManager
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        MobileAds.initialize(this) {}
        InterstitialAdManager.loadAd(this)

        val database = DatabaseProvider.getDatabase(this)
        val repository = QuestionRepository(database.questionDao())

        lifecycleScope.launch {
            val prefs = getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
            val lastUpdated = prefs.getLong("qna_json_last_modified", 0L)
            
            // Get the asset's modification time
            // Note: AssetManager.openFd() might not work for compressed assets in some APKs,
            // but for development it's often okay. A safer way is checking a version in the JSON.
            // For now, we'll try a simpler approach: check if empty OR if we want to force refresh.
            
            // To be robust across all Android versions and APK packaging:
            // Let's use a "version" check or just check if we should refresh.
            // Since the user wants it to reflect "right away", we can check the file's CRC or just 
            // use a version code from build.gradle or similar.
            
            val currentVersionCode = packageManager.getPackageInfo(packageName, 0).longVersionCode
            val lastVersionCode = prefs.getLong("last_version_code", 0L)

            if (repository.getSubjects().first().isEmpty() || currentVersionCode > lastVersionCode) {
                DatabaseProvider.refreshDatabase(this@MainActivity, database)
                prefs.edit()
                    .putLong("last_version_code", currentVersionCode)
                    .apply()
            }
        }

        setContent {
            ExamPracticeTheme {
                AppNavigation(repository = repository)
            }
        }
    }
}
