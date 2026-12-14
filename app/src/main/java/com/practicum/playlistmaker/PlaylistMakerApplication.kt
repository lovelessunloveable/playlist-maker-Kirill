package com.practicum.playlistmaker

import android.app.Application
import com.practicum.playlistmaker.data.di.repositoryModule
import com.practicum.playlistmaker.ui.search.di.searchViewModelModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class PlaylistMakerApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@PlaylistMakerApplication)
            modules(repositoryModule, searchViewModelModule)
        }
    }
}
