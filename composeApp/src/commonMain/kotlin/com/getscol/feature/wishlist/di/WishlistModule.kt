package com.getscol.feature.wishlist.di

import com.getscol.feature.compare.presentation.CompareViewModel
import com.getscol.feature.wishlist.data.api_service.WishlistApiService
import com.getscol.feature.wishlist.data.api_service.WishlistApiServiceImpl
import com.getscol.feature.wishlist.data.repository.WishlistRepositoryImpl
import com.getscol.feature.wishlist.domain.repository.WishlistRepository
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val wishlistModule = module {
    singleOf(::WishlistApiServiceImpl).bind<WishlistApiService>()
    singleOf(::WishlistRepositoryImpl).bind<WishlistRepository>()
    viewModelOf(::CompareViewModel)
}
