package com.getscol.core.di

import com.getscol.auth.di.authModule
import com.getscol.core.feature_components.upload.di.pdfUploadModule
import com.getscol.feature.academic_form.di.academicModule
import com.getscol.feature.application.applicationModule
import com.getscol.feature.consultant.di.consultantModule
import com.getscol.feature.course_details.di.courseDetailsModule
import com.getscol.feature.home.di.homeModule
import com.getscol.feature.profile.di.profileModule
import com.getscol.feature.search.di.searchModule
import com.getscol.feature.wishlist.di.wishlistModule
import org.koin.core.module.Module

expect val platformModule: Module

fun appModules() = listOf(
    platformModule,
    networkModule,
    storageModule,
    authModule,
    sessionModule,
    wishlistModule,
    homeModule,
    searchModule,
    academicModule,
    courseDetailsModule,
    profileModule,
    pdfUploadModule,
    applicationModule,
    consultantModule,
    profileModule
)


