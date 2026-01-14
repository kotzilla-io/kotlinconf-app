package org.jetbrains.kotlinconf

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import io.kotzilla.sdk.analytics.koin.analytics
import io.kotzilla.sdk.config.Environment
import kotlinx.browser.window
import org.jetbrains.kotlinconf.ui.initCoil
import org.jetbrains.kotlinconf.utils.Logger
import org.jetbrains.skiko.wasm.onWasmReady
import org.w3c.dom.get

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    initCoil()

    val supportsNotifications = window["supportsNotifications"] as? Boolean ?: false
    initApp(
        platformLogger = object : Logger {
            override fun log(tag: String, lazyMessage: () -> String) {
                console.log(tag, lazyMessage())
            }
        },
        platformModule = platformModule,
        flags = Flags(
            supportsNotifications = supportsNotifications
        ),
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

    onWasmReady {
        ComposeViewport("ComposeApp") {
            App()
        }
    }
}
