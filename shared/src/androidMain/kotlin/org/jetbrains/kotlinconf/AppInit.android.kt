package org.jetbrains.kotlinconf

import android.app.Application
import androidx.preference.PreferenceManager
import com.mmk.kmpnotifier.notification.configuration.NotificationPlatformConfiguration
import com.russhwolf.settings.ObservableSettings
import com.russhwolf.settings.SharedPreferencesSettings
import org.jetbrains.kotlinconf.utils.AndroidLogger
import org.jetbrains.kotlinconf.utils.Logger
import org.koin.core.annotation.Module
import org.koin.core.annotation.Property
import org.koin.core.annotation.Singleton

@Module
actual class PlatformModule {

    @Singleton
    fun flags() = Flags()

    @Singleton
    fun logger(): Logger = AndroidLogger()

    @Singleton
    fun observableSettings(application: Application): ObservableSettings =
        SharedPreferencesSettings(PreferenceManager.getDefaultSharedPreferences(application))

    @Singleton
    fun notificationPlatformConfiguration(
        @Property("notificationIconResId") notificationIconResId : Int,
        @Property("showPushNotification") showPushNotification : Boolean,
    ) :NotificationPlatformConfiguration =
        NotificationPlatformConfiguration.Android(
            showPushNotification = showPushNotification,
            notificationIconResId = notificationIconResId,
        )

    @Singleton
    fun localNotificationService(
        timeProvider: TimeProvider,
        application: Application,
        logger: Logger,
        @Property("notificationIconResId") notificationIconResId : Int,
    ): LocalNotificationService = AndroidLocalNotificationService(
        timeProvider = timeProvider,
        context = application,
        iconId = notificationIconResId,
        logger = logger,
    )
}