package com.getscol

import android.app.Application
import android.content.pm.ApplicationInfo
import com.getscol.core.data.storage.initializeAndroidContext
import com.getscol.core.di.initKoin
import com.getscol.core.utils.AppLogger
import org.getscol.scol_chuker.CmpChucker
import org.koin.android.ext.koin.androidContext
import timber.log.Timber

class ScolApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initializeAndroidContext(this)

        val isDebuggable = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        if (isDebuggable) {
            Timber.plant(Timber.DebugTree())
        } else {
            AppLogger.disableLogging()
        }

        initKoin {
            androidContext(this@ScolApplication)
        }

        CmpChucker.init(this)


        // Start the platform network monitor to update NetworkStatus
        NetworkMonitor.start(this)
    }
}