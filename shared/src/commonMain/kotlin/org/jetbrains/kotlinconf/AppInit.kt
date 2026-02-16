package org.jetbrains.kotlinconf

import com.mmk.kmpnotifier.notification.NotifierManager
import com.mmk.kmpnotifier.notification.NotifierManager.Listener
import com.mmk.kmpnotifier.notification.PayloadData
import com.mmk.kmpnotifier.notification.configuration.NotificationPlatformConfiguration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.jetbrains.kotlinconf.navigation.navigateToSession
import org.jetbrains.kotlinconf.storage.ApplicationStorage
import org.jetbrains.kotlinconf.utils.BufferedDelegatingLogger
import org.jetbrains.kotlinconf.utils.DebugLogger
import org.jetbrains.kotlinconf.utils.Logger
import org.jetbrains.kotlinconf.utils.NoopProdLogger
import org.jetbrains.kotlinconf.utils.TaggedLogger
import org.jetbrains.kotlinconf.utils.tagged
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.KoinApplication
import org.koin.core.annotation.Module
import org.koin.core.annotation.Named
import org.koin.core.annotation.Singleton
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.includes
import org.koin.plugin.module.dsl.startKoin

@Module
expect class PlatformModule

@Module(includes = [PlatformModule::class])
@ComponentScan
@Configuration
class AppModule {

    @Singleton
    fun appScope() = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Singleton
    fun APIClient(applicationStorage: ApplicationStorage, appLogger: Logger, platformFlags: Flags): APIClient {
        val flags = applicationStorage.getFlagsBlocking()
        val endpoint = when {
            flags != null && (flags != platformFlags) -> URLs.STAGING_URL
            else -> URLs.PRODUCTION_URL
        }
        return APIClient(endpoint, appLogger)
    }

    @Singleton
    fun timeProvider(applicationStorage: ApplicationStorage, appLogger: Logger, apiClient : APIClient): TimeProvider {
        val flags = applicationStorage.getFlagsBlocking()
        return when {
            flags != null && flags.useFakeTime -> FakeTimeProvider(appLogger)
            else -> ServerBasedTimeProvider(apiClient)
        }
    }
}

@KoinApplication
class KotlinConfKoinApplication

fun initKoinApp(koinAppDeclaration: KoinAppDeclaration? = null) {
    startKoin<KotlinConfKoinApplication> {
        includes(koinAppDeclaration)
    }
}

@Named("initLogging")
@Singleton(createdAtStart = true)
fun initLogging(
    appScope: CoroutineScope,
    platformLogger: Logger,
    bufferedDelegatingLogger: BufferedDelegatingLogger,
    applicationStorage: ApplicationStorage,
) {
    appScope.launch {
        val flags = applicationStorage.getFlags().first()
        bufferedDelegatingLogger.attach(
            when {
                flags != null && flags.debugLogging -> DebugLogger(platformLogger)
                else -> NoopProdLogger()
            }
        )
    }
}

@Named("initNotifier")
@Singleton(createdAtStart = true)
fun initNotifier(
    configuration: NotificationPlatformConfiguration,
    logger: Logger,
) {
    NotifierManager.initialize(configuration)
    NotifierManager.addListener(object : Listener {
        var taggedLogger: TaggedLogger = logger.tagged("KMPNotifier")

        override fun onNotificationClicked(data: PayloadData) {
            super.onNotificationClicked(data)
            taggedLogger.log { "Notification clicked with $data" }

            val sessionId = data[PushNotificationConstants.KEY_SESSION_ID] as? String
            if (sessionId != null) {
                taggedLogger.log { "Navigating to session: $sessionId" }
                navigateToSession(SessionId(sessionId))
                return
            }

            taggedLogger.log { "No data to navigate with, ignoring notification" }
        }

        override fun onNewToken(token: String) {
            taggedLogger.log { "New token received: $token" }
        }
    })
}
