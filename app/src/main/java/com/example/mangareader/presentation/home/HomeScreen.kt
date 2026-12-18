package com.example.mangareader.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mangareader.domain.model.Manga
import com.example.mangareader.presentation.components.MangaCard
import com.example.mangareader.ui.theme.BackgroundDark
import com.example.mangareader.ui.theme.CardDark
import com.example.mangareader.ui.theme.ErrorRed
import com.example.mangareader.ui.theme.PurpleAccent
import com.example.mangareader.ui.theme.PurpleLight
import com.example.mangareader.ui.theme.TextPrimary
import com.example.mangareader.ui.theme.TextSecondary
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = koinViewModel(),
    onMangaClick: (Manga) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchText = uiState.searchQuery

    Scaffold(
        containerColor = BackgroundDark
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 18.dp)
        ) {
            Text(
                text = "MangaReader",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.padding(top = 24.dp)
            )

            Text(
                text = "Твоя любимая манга в одном месте",
                fontSize = 14.sp,
                color = TextSecondary,
                modifier = Modifier.padding(
                    top = 5.dp,
                    bottom = 22.dp
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchText,
                    onValueChange = {
                        viewModel.onEvent(
                            HomeEvent.SearchQueryChanged(it)
                        )
                    },
                    modifier = Modifier.weight(1f),
                    placeholder = {
                        Text(
                            text = "Поиск манги...",
                            color = TextSecondary
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = PurpleAccent,
                        unfocusedBorderColor = CardDark,
                        cursorColor = PurpleLight,
                        focusedContainerColor = CardDark,
                        unfocusedContainerColor = CardDark
                    )
                )

                Button(
                    onClick = {
                        viewModel.onEvent(HomeEvent.Search)
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PurpleAccent,
                        contentColor = TextPrimary
                    ),
                    contentPadding = PaddingValues(
                        horizontal = 16.dp,
                        vertical = 16.dp
                    )
                ) {
                    Text("Найти")
                }
            }

            if (uiState.isOffline) {
                Text(
                    text = "Вы офлайн · Показаны сохранённые данные",
                    color = PurpleLight,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        top = 26.dp,
                        bottom = 16.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Популярная манга",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )

                if (uiState.isLoading && uiState.mangaList.isNotEmpty()) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = PurpleAccent,
                        strokeWidth = 2.dp
                    )
                }
            }

            when {
                uiState.isLoading && uiState.mangaList.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 50.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(
                            color = PurpleAccent
                        )

                        Text(
                            text = "Загружаем мангу...",
                            color = TextSecondary,
                            modifier = Modifier.padding(top = 14.dp)
                        )
                    }
                }

                uiState.error != null && uiState.mangaList.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 30.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = uiState.error ?: "Произошла ошибка",
                            color = ErrorRed
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = {
                                viewModel.onEvent(HomeEvent.Retry)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PurpleAccent
                            )
                        ) {
                            Text("Повторить")
                        }
                    }
                }

                uiState.mangaList.isEmpty() -> {
                    Text(
                        text = "Манга не найдена",
                        color = TextSecondary,
                        modifier = Modifier.padding(top = 20.dp)
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(
                            items = uiState.mangaList,
                            key = { manga -> manga.id }
                        ) { manga ->
                            MangaCard(
                                manga = manga,
                                onClick = {
                                    onMangaClick(manga)
                                }
                            )
                        }

                        if (uiState.hasNextPage) {
                            item {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            top = 4.dp,
                                            bottom = 12.dp
                                        ),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    if (uiState.isLoadingMore) {
                                        CircularProgressIndicator(
                                            color = PurpleAccent,
                                            modifier = Modifier.size(28.dp)
                                        )

                                        Text(
                                            text = "Загружаем следующую страницу...",
                                            color = TextSecondary,
                                            fontSize = 13.sp,
                                            modifier = Modifier.padding(top = 10.dp)
                                        )
                                    } else {
                                        Button(
                                            onClick = {
                                                viewModel.onEvent(HomeEvent.LoadMore)
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = PurpleAccent,
                                                contentColor = TextPrimary
                                            ),
                                            shape = RoundedCornerShape(14.dp)
                                        ) {
                                            Text("Загрузить ещё")
                                        }
                                    }
                                }
                            }
                        }

                        if (uiState.error != null && uiState.mangaList.isNotEmpty()) {
                            item {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = uiState.error ?: "",
                                        color = ErrorRed
                                    )

                                    Button(
                                        onClick = {
                                            viewModel.onEvent(HomeEvent.LoadMore)
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = PurpleAccent
                                        )
                                    ) {
                                        Text("Повторить загрузку")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
