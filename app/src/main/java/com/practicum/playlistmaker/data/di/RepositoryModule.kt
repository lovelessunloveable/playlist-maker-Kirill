package com.practicum.playlistmaker.data.di

import com.practicum.playlistmaker.data.NetworkClient
import com.practicum.playlistmaker.data.network.RetrofitNetworkClient
import com.practicum.playlistmaker.data.network.Storage
import com.practicum.playlistmaker.data.network.TracksRepositoryImpl
import com.practicum.playlistmaker.domain.api.TrackSearchInteractor
import com.practicum.playlistmaker.domain.api.TracksRepository
import com.practicum.playlistmaker.domain.impl.TrackSearchInteractorImpl
import org.koin.dsl.module

val repositoryModule = module {
    single { Storage() }
    factory<NetworkClient> { RetrofitNetworkClient(get()) }
    factory<TracksRepository> { TracksRepositoryImpl(get()) }
    factory<TrackSearchInteractor> { TrackSearchInteractorImpl(get()) }
}
