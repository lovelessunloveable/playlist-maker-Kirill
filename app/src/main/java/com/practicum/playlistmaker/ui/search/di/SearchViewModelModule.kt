package com.practicum.playlistmaker.ui.search.di

import com.practicum.playlistmaker.ui.search.SearchViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val searchViewModelModule = module {
    viewModel { SearchViewModel(get()) }
}
