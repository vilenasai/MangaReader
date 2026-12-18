package com.example.mangareader.presentation.details

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.mangareader.domain.model.Manga
import org.koin.androidx.compose.koinViewModel

private val BackgroundDark = Color(0xFF111015)
private val CardDark = Color(0xFF211B2B)
private val PurpleAccent = Color(0xFF9B5DE5)
private val PurpleLight = Color(0xFFC6A0FF)
private val TextPrimary = Color(0xFFFFFFFF)
private val TextSecondary = Color(0xFFAAA0B5)

@Composable
fun MangaDetailsScreen(
    manga: Manga,
    onBackClick: () -> Unit,
    viewModel: MangaDetailsViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var isDescriptionExpanded by rememberSaveable(manga.id) {
        mutableStateOf(false)
    }

    LaunchedEffect(manga.id) {
        viewModel.onEvent(MangaDetailsEvent.LoadManga(manga))
    }

    val description = remember(manga.description) {
        manga.description
            .replace(Regex("<[^>]*>"), "")
            .replace("&nbsp;", " ")
            .replace("&quot;", "\"")
            .replace("&amp;", "&")
            .ifBlank { "Описание пока отсутствует." }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .verticalScroll(rememberScrollState())
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Text(
                    text = "‹",
                    fontSize = 36.sp,
                    color = TextPrimary
                )
            }

            Text(
                text = "Информация о манге",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        if (uiState.isLoading && uiState.manga == null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 80.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(
                    color = PurpleAccent
                )

                Text(
                    text = "Загружаем информацию...",
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        } else {
            AsyncImage(
                model = manga.coverUrl,
                contentDescription = manga.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
                    .clip(RoundedCornerShape(20.dp)),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = manga.title,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DetailTag(text = manga.status)

                manga.year?.let {
                    DetailTag(text = it.toString())
                }
            }

            if (manga.genres.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = manga.genres.joinToString(" • "),
                    fontSize = 14.sp,
                    color = PurpleLight
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = {
                    viewModel.onEvent(
                        MangaDetailsEvent.ToggleFavorite
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (uiState.isFavorite) {
                        CardDark
                    } else {
                        PurpleAccent
                    },
                    contentColor = TextPrimary
                )
            ) {
                Text(
                    text = if (uiState.isFavorite) {
                        "♥  В избранном"
                    } else {
                        "♡  Добавить в избранное"
                    },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            uiState.error?.let { error ->
                Text(
                    text = error,
                    color = Color(0xFFFF8A8A),
                    modifier = Modifier.padding(top = 10.dp)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Описание",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = description,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                color = TextSecondary,
                maxLines = if (isDescriptionExpanded) {
                    Int.MAX_VALUE
                } else {
                    5
                }
            )

            Text(
                text = if (isDescriptionExpanded) {
                    "Свернуть описание"
                } else {
                    "Показать полностью"
                },
                fontSize = 13.sp,
                color = PurpleLight,
                modifier = Modifier
                    .padding(top = 10.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(CardDark)
                    .clickable {
                        isDescriptionExpanded = !isDescriptionExpanded
                    }
                    .padding(
                        horizontal = 12.dp,
                        vertical = 8.dp
                    )
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun DetailTag(
    text: String
) {
    Text(
        text = text,
        modifier = Modifier
            .background(
                color = CardDark,
                shape = RoundedCornerShape(10.dp)
            )
            .padding(
                horizontal = 12.dp,
                vertical = 7.dp
            ),
        fontSize = 13.sp,
        color = PurpleLight
    )
}
