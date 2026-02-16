package org.jetbrains.kotlinconf

import com.mmk.kmpnotifier.notification.configuration.NotificationPlatformConfiguration
import com.russhwolf.settings.ObservableSettings
import org.jetbrains.kotlinconf.storage.createSettings
import org.jetbrains.kotlinconf.utils.Logger
import org.koin.core.annotation.Module
import org.koin.core.annotation.Singleton

@Module
actual class PlatformModule {
    @Singleton
    fun flags() =
        Flags(supportsNotifications = false)

    @Singleton
    fun logger(): Logger = JvmLogger()

    @Singleton
    fun observableSettings(): ObservableSettings = createSettings()

    @Singleton
    fun notificationPlatformConfiguration() :NotificationPlatformConfiguration =
        NotificationPlatformConfiguration.Desktop(
            showPushNotification = false,
            notificationIconPath = null,
        )
}