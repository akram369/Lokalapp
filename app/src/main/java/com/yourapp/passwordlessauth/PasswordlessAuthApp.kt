package com.yourapp.passwordlessauth

import android.app.Application
import timber.log.Timber

class PasswordlessAuthApp : Application() {

    override fun onCreate() {
        super.onCreate()
        Timber.plant(Timber.DebugTree())
    }
}
