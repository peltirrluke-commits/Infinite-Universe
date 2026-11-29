package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.auth.AuthScreen
import com.example.auth.authStateFlow
import com.example.firebase.configureAppCheck
import com.example.ui.ForgeRootScreen
import com.example.ui.theme.AetherForgeTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            AetherForgeTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var isLocalSandbox by rememberSaveable { mutableStateOf(false) }
    val user = currentUser

    if (user != null) {
        key(user.uid) {
            ForgeRootScreen(
                currentUserId = user.uid,
                currentDisplayName = user.displayName ?: user.email?.substringBefore("@") ?: "Explorer",
                isSandbox = false,
                onExitSandbox = {}
            )
        }
    } else if (isLocalSandbox) {
        key("local_sandbox") {
            ForgeRootScreen(
                currentUserId = "local_sandbox",
                currentDisplayName = "Local Explorer",
                isSandbox = true,
                onExitSandbox = { isLocalSandbox = false }
            )
        }
    } else {
        AuthScreen(
            onAuthSuccess = { isLocalSandbox = false },
            onEnterLocalSandbox = { isLocalSandbox = true }
        )
    }
}
