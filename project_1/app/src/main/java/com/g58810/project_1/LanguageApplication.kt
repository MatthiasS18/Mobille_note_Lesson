package com.g58810.project_1

import android.app.Application
import com.yariksoffice.lingver.Lingver

/**
 * Application class responsible for initializing language settings using Lingver library.
 */
class LanguageApplication : Application() {

    /**
     * Called when the application is starting. It initializes language settings using Lingver library.
     */
    override fun onCreate() {
        super.onCreate()
        Lingver.init(this)
    }
}