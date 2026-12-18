package com.example.mangareader.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mangareader.data.repository.MangaRepository
import com.example.mangareader.domain.model.Manga
import com.example.mangareader.presentation.details.MangaDetailsScreen
import com.example.mangareader.presentation.favorites.FavoritesScreen
import com.example.mangareader.presentation.favorites.FavoritesViewModel
import com.example.mangareader.presentation.home.HomeScreen
import com.example.mangareader.presentation.home.HomeViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

private const val CATALOG_ROUTE = "catalog"
private const val FAVORITES_ROUTE = "favorites"
private const val DETAILS_ROUTE = "details/{mangaId}"

private val BackgroundDark = Color(0xFF111015)
private val PurpleAccent = Color(0xFF9B5DE5)
private val TextSecondary = Color(0xFFAAA0B5)

private data class BottomItem(
    val route: String,
    val title: String,
    val symbol: String
)

private val bottomItems = listOf(
    BottomItem(
        route = CATALOG_ROUTE,
        title = "Каталог",
        symbol = "⌕"
    ),
    BottomItem(
        route = FAVORITES_ROUTE,
        title = "Избранное",
        symbol = "♡"
    )
)

@Composable
fun MangaNavigation() {
    val navController = rememberNavController()

    val homeViewModel: HomeViewModel = koinViewModel()
    val favoritesViewModel: FavoritesViewModel = koinViewModel()

    val homeUiState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val favoritesUiState by favoritesViewModel.uiState.collectAsStateWithLifecycle()

    val mangaList = homeUiState.mangaList
    val favorites = favoritesUiState.favorites

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        containerColor = BackgroundDark,
        bottomBar = {
            if (currentRoute != DETAILS_ROUTE) {
                NavigationBar(
                    containerColor = BackgroundDark,
                    contentColor = Color.White
                ) {
                    bottomItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(CATALOG_ROUTE) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Text(
                                    text = item.symbol,
                                    color = if (currentRoute == item.route) {
                                        PurpleAccent
                                    } else {
                                        TextSecondary
                                    }
                                )
                            },
                            label = {
                                Text(item.title)
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PurpleAccent,
                                selectedTextColor = PurpleAccent,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary,
                                indicatorColor = Color(0xFF211B2B)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = CATALOG_ROUTE,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(CATALOG_ROUTE) {
                HomeScreen(
                    viewModel = homeViewModel,
                    onMangaClick = { manga ->
                        navController.navigate("details/${manga.id}")
                    }
                )
            }

            composable(FAVORITES_ROUTE) {
                FavoritesScreen(
                    viewModel = favoritesViewModel,
                    onMangaClick = { manga ->
                        navController.navigate("details/${manga.id}")
                    }
                )
            }

            composable(
                route = DETAILS_ROUTE,
                arguments = listOf(
                    navArgument("mangaId") {
                        type = NavType.StringType
                    }
                )
            ) { backStackEntry ->
                val mangaId = backStackEntry.arguments
                    ?.getString("mangaId")

                val initialManga = mangaList.firstOrNull {
                    it.id == mangaId
                } ?: favorites.firstOrNull {
                    it.id == mangaId
                }

                if (mangaId != null) {
                    MangaDetailsRoute(
                        mangaId = mangaId,
                        initialManga = initialManga,
                        onBackClick = {
                            navController.popBackStack()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun MangaDetailsRoute(
    mangaId: String,
    initialManga: Manga?,
    onBackClick: () -> Unit
) {
    val repository: MangaRepository = koinInject()

    var manga by remember(mangaId) {
        mutableStateOf(initialManga)
    }

    var isLoading by remember(mangaId) {
        mutableStateOf(initialManga == null)
    }

    var error by remember(mangaId) {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(mangaId) {
        if (manga == null) {
            isLoading = true

            try {
                manga = repository.getMangaById(mangaId)

                if (manga == null) {
                    error = "Манга не найдена в сохранённых данных"
                }
            } catch (e: Exception) {
                error = e.message ?: "Не удалось загрузить информацию"
            } finally {
                isLoading = false
            }
        }
    }

    when {
        manga != null -> {
            MangaDetailsScreen(
                manga = manga!!,
                onBackClick = onBackClick
            )
        }

        isLoading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = PurpleAccent
                )
            }
        }

        else -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = error ?: "Не удалось открыть мангу",
                    color = TextSecondary
                )

                TextButton(
                    onClick = onBackClick,
                    modifier = Modifier.padding(top = 12.dp)
                ) {
                    Text("Назад")
                }
            }
        }
    }
}
