package org.jetbrains.kotlinconf

import com.mmk.kmpnotifier.notification.configuration.NotificationPlatformConfiguration
import com.russhwolf.settings.NSUserDefaultsSettings
import com.russhwolf.settings.ObservableSettings
import org.jetbrains.kotlinconf.utils.Logger
import org.koin.core.annotation.Module
import org.koin.core.annotation.Singleton
import platform.Foundation.NSUserDefaults

@Module
actual class PlatformModule {

    @Singleton
    fun flags() =
        Flags(
            enableBackOnMainScreens = false,
            rippleEnabled = false,
            hideKeyboardOnDrag = true,
        )

    @Singleton
    fun logger(): Logger = IOSLogger()

    @Singleton
    fun observableSettings(): ObservableSettings = NSUserDefaultsSettings(NSUserDefaults.standardUserDefaults)

    @Singleton
    fun notificationPlatformConfiguration() :NotificationPlatformConfiguration =
        NotificationPlatformConfiguration.Ios(
            showPushNotification = true,
            askNotificationPermissionOnStart = false,
            notificationSoundName = null,
        )
}