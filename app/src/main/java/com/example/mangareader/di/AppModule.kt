package com.example.mangareader.di

import androidx.room.Room
import com.example.mangareader.data.local.MangaDatabase
import com.example.mangareader.data.remote.RetrofitClient
import com.example.mangareader.data.repository.FavoriteRepository
import com.example.mangareader.data.repository.MangaRepository
import com.example.mangareader.presentation.details.MangaDetailsViewModel
import com.example.mangareader.presentation.favorites.FavoritesViewModel
import com.example.mangareader.presentation.home.HomeViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {

    single {
        RetrofitClient.api
    }

    single {
        Room.databaseBuilder(
            get(),
            MangaDatabase::class.java,
            "manga_database"
        )
            .addMigrations(MangaDatabase.MIGRATION_1_2)
            .build()
    }

    single {
        get<MangaDatabase>().favoriteMangaDao()
    }

    single {
        get<MangaDatabase>().mangaDao()
    }

    single {
        MangaRepository(
            api = get(),
            mangaDao = get()
        )
    }

    single {
        FavoriteRepository(get())
    }

    viewModel {
        HomeViewModel(
            repository = get(),
            savedStateHandle = get()
        )
    }

    viewModel {
        FavoritesViewModel(get())
    }

    viewModel {
        MangaDetailsViewModel(get())
    }
}
