package com.example.kasirumkm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.kasirumkm.ui.theme.KasirUMKMTheme

import com.example.kasirumkm.view.KasirUmkmApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KasirUMKMTheme {
                KasirUmkmApp()
            }
        }
    }
}
