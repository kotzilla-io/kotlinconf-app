package org.jetbrains.kotlinconf.android

import android.app.Application
import com.jetbrains.kotlinconf.R
import org.jetbrains.kotlinconf.initKoinApp
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.logger.Level

class KotlinConfApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        initKoinApp {
            properties(
                mapOf(
                    "notificationIconResId" to R.drawable.kotlinconf_notification_icon,
                    "showPushNotification" to true,
                )
            )
            androidLogger(Level.DEBUG)
            androidContext(this@KotlinConfApplication)
        }
    }
}