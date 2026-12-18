package com.example.mangareader.presentation.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mangareader.domain.model.Manga
import com.example.mangareader.presentation.components.MangaCard
import com.example.mangareader.ui.theme.PurpleAccent
import com.example.mangareader.ui.theme.PurpleLight
import com.example.mangareader.ui.theme.TextPrimary
import com.example.mangareader.ui.theme.TextSecondary
import org.koin.androidx.compose.koinViewModel

@Composable
fun FavoritesScreen(
    viewModel: FavoritesViewModel = koinViewModel(),
    onMangaClick: (Manga) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp)
    ) {
        Text(
            text = "Избранное",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.padding(
                top = 24.dp,
                bottom = 20.dp
            )
        )

        when {
            uiState.isLoading -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        color = PurpleAccent
                    )

                    Text(
                        text = "Загружаем избранное...",
                        color = TextSecondary,
                        modifier = Modifier.padding(top = 14.dp)
                    )
                }
            }

            uiState.error != null && uiState.favorites.isEmpty() -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = uiState.error
                            ?: "Не удалось загрузить избранное",
                        color = PurpleLight
                    )
                }
            }

            uiState.favorites.isEmpty() -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 50.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "♡",
                        fontSize = 56.sp,
                        color = PurpleLight
                    )

                    Text(
                        text = "Здесь пока пусто",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.padding(top = 12.dp)
                    )

                    Text(
                        text = "Добавляй понравившуюся мангу в избранное",
                        fontSize = 13.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(
                        items = uiState.favorites,
                        key = { manga -> manga.id }
                    ) { manga ->
                        MangaCard(
                            manga = manga,
                            onClick = {
                                onMangaClick(manga)
                            }
                        )
                    }
                }
            }
        }
    }
}
