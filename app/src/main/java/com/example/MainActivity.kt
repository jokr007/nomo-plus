package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.GrowthRepository
import com.example.data.LocalStudioFallbackStore
import com.example.ui.AuthScreen
import com.example.ui.GrowthViewModel
import com.example.ui.MainGrowthStudioScreen
import com.example.ui.UserPointsViewModel
import com.example.ui.theme.MyApplicationTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var isDarkTheme by rememberSaveable { mutableStateOf(true) }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MyApplicationTheme(darkTheme = isDarkTheme) {
                    AppNavigation(
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = { isDarkTheme = !isDarkTheme }
                    )
                }
            }
        }
    }
}

@Composable
fun AppNavigation(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var localStudioSessionActive by rememberSaveable { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    val activeUid = currentUser?.uid
        ?: if (localStudioSessionActive) LocalStudioFallbackStore.LOCAL_STUDIO_USER_ID else null

    if (activeUid == null) {
        AuthScreen(
            onAuthSuccess = {
                currentUser = Firebase.auth.currentUser
                if (currentUser == null) {
                    localStudioSessionActive = true
                }
            },
            isDarkTheme = isDarkTheme,
            onToggleTheme = onToggleTheme
        )
    } else {
        key(activeUid) {
            val growthViewModel: GrowthViewModel = viewModel(
                key = "growth_$activeUid",
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        GrowthViewModel(
                            repository = GrowthRepository(db),
                            currentUserId = activeUid
                        )
                    }
                }
            )

            val userPointsViewModel: UserPointsViewModel = viewModel(
                key = "points_$activeUid",
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        UserPointsViewModel(
                            repository = GrowthRepository(db),
                            currentUserId = activeUid
                        )
                    }
                }
            )

            MainGrowthStudioScreen(
                viewModel = growthViewModel,
                userPointsViewModel = userPointsViewModel,
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onSignOutComplete = {
                    currentUser = null
                    localStudioSessionActive = false
                }
            )
        }
    }
}
