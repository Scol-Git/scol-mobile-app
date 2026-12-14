package com.getscol.feature.search.di

import com.getscol.feature.search.data.api_service.SearchApiService
import com.getscol.feature.search.data.api_service.SearchApiServiceImpl
import com.getscol.feature.search.data.repository.SearchRepositoryImpl
import com.getscol.feature.search.domain.repository.SearchRepository
import com.getscol.feature.search.presentation.advance_search.AdvancedSearchViewModel
import com.getscol.feature.search.presentation.search_result.SearchResultsViewModel
import com.getscol.feature.search.presentation.search.SearchViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val searchModule = module {
    singleOf(::SearchApiServiceImpl).bind<SearchApiService>()
    singleOf(::SearchRepositoryImpl).bind<SearchRepository>()
    viewModelOf(::SearchViewModel)
    viewModelOf(::AdvancedSearchViewModel)
    viewModelOf(::SearchResultsViewModel)
}
