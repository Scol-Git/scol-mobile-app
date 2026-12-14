package com.getscol.core.di

import com.getscol.core.data.storage.DataStoreLocalStorage
import com.getscol.core.data.storage.LocalStorage
import com.getscol.core.data.storage.createPlatformDataStore
import org.koin.dsl.module

val storageModule = module {
    single { createPlatformDataStore() }
    single<LocalStorage> { DataStoreLocalStorage(get()) }
}