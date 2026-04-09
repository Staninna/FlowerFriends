package com.staninna.flowerfriends

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.staninna.flowerfriends.ui.FlowerFriendsApp
import com.staninna.flowerfriends.ui.theme.FlowerFriendsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FlowerFriendsTheme {
                FlowerFriendsApp()
            }
        }
    }
}
