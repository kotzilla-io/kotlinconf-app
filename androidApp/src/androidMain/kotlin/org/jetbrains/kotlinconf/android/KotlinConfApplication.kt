package org.jetbrains.kotlinconf.android

import android.app.Application
import com.jetbrains.kotlinconf.R
import com.mmk.kmpnotifier.notification.configuration.NotificationPlatformConfiguration
import io.kotzilla.sdk.analytics.koin.analytics
import io.kotzilla.sdk.config.Environment
import org.jetbrains.kotlinconf.initApp
import org.jetbrains.kotlinconf.platformModule
import org.jetbrains.kotlinconf.utils.AndroidLogger
import org.koin.android.ext.koin.androidContext

class KotlinConfApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        initApp(
            platformLogger = AndroidLogger(),
            platformModule = platformModule(
                application = this,
                notificationIconId = R.drawable.kotlinconf_notification_icon,
                notificationConfig = NotificationPlatformConfiguration.Android(
                    notificationIconResId = R.drawable.kotlinconf_notification_icon,
                    showPushNotification = true,
                ),
            ),
            koinConfig = {
                androidContext(this@KotlinConfApplication)
                analytics {
                    setEnvironment(Environment.Prod)
                    onConfig {
                        useDebugLogs = true
                        refreshRate = 30_000L
                    }
                }
            }
        )
    }
}
