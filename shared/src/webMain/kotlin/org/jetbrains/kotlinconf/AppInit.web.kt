package org.jetbrains.kotlinconf

import com.mmk.kmpnotifier.notification.configuration.NotificationPlatformConfiguration
import com.russhwolf.settings.ExperimentalSettingsApi
import com.russhwolf.settings.ObservableSettings
import com.russhwolf.settings.StorageSettings
import com.russhwolf.settings.observable.makeObservable
import org.jetbrains.kotlinconf.utils.Logger
import org.koin.core.annotation.Module
import org.koin.core.annotation.Property
import org.koin.core.annotation.Singleton

@Module
actual class PlatformModule {
    @Singleton
    fun flags(@Property("supportsNotifications") supportsNotifications : Boolean) =
        Flags(
            supportsNotifications = supportsNotifications
        )

    @Singleton
    fun logger(): Logger = object : Logger {
        override fun log(tag: String, lazyMessage: () -> String) {
            println("[$tag] ${lazyMessage()}")
        }
    }

    @OptIn(ExperimentalSettingsApi::class)
    @Singleton
    fun observableSettings(): ObservableSettings =  StorageSettings().makeObservable()

    @Singleton
    fun LocalNotificationService(timeProvider: TimeProvider) : LocalNotificationService = ServiceWorkerLocalNotificationService(timeProvider)

    @Singleton
    fun notificationPlatformConfiguration() :NotificationPlatformConfiguration =
        NotificationPlatformConfiguration.Web(false, null)
}