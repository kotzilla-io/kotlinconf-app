package org.jetbrains.kotlinconf

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.mmk.kmpnotifier.notification.configuration.NotificationPlatformConfiguration
import com.russhwolf.settings.ObservableSettings
import io.kotzilla.sdk.analytics.koin.analytics
import io.kotzilla.sdk.config.Environment
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.kotlinconf.generated.resources.Res
import org.jetbrains.kotlinconf.generated.resources.app_name
import org.jetbrains.kotlinconf.storage.createSettings
import org.jetbrains.kotlinconf.utils.Logger
import org.koin.dsl.module

private val platformModule = module {
    single<ObservableSettings> { createSettings() }
    single<LocalNotificationService> { EmptyLocalNotificationService() }
    single<NotificationPlatformConfiguration> {
        NotificationPlatformConfiguration.Desktop(
            showPushNotification = false,
            notificationIconPath = null,
        )
    }
}

class JvmLogger : Logger {
    override fun log(tag: String, lazyMessage: () -> String) {
        println("[$tag] ${lazyMessage()}")
    }
}

fun main() {
    initApp(
        platformLogger = JvmLogger(),
        platformModule = platformModule,
        flags = Flags(supportsNotifications = false),
        koinConfig = {
            analytics {
                setApiKey("ktz-sdk-73DnYPeCNmPXpFqsZdX9DRDWR-chNiOIxNteezJQl0k")
                setVersion("1.0-2.0.0")
                setEnvironment(Environment.Prod)
                onConfig {
                    useDebugLogs = true
                    refreshRate = 30_000L
                }
            }
        }
    )

    System.setProperty("apple.awt.application.appearance", "system")

    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = stringResource(Res.string.app_name),
            alwaysOnTop = true,
            state = rememberWindowState(width = 600.dp, height = 800.dp),
        ) {
            App()
        }
    }
}
