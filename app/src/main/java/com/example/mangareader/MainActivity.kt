package com.example.mangareader

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.mangareader.navigation.MangaNavigation
import com.example.mangareader.ui.theme.MangaReaderTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MangaReaderTheme {
                MangaNavigation()
            }
        }
    }
}
