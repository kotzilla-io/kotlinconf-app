package org.jetbrains.kotlinconf.backend

import io.ktor.client.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.serialization.json.Json
import org.jetbrains.kotlinconf.backend.di.KoinApp
import org.koin.core.module.dsl.onClose
import org.koin.core.module.dsl.withOptions
import org.koin.dsl.module
import org.koin.dsl.onClose
import org.koin.ktor.ext.getKoin
import org.koin.ktor.plugin.Koin
import org.koin.plugin.module.dsl.create
import org.koin.plugin.module.dsl.withConfiguration

fun Application.diModule() {
    install(Koin) {
        withConfiguration<KoinApp>()
        modules(
        module {
                single<CoroutineScope> { this@diModule }
                single { create(::createClient) } withOptions {
                    onClose { it?.close() }
                }
                single { environment.config }
            }
        )
    }

    monitor.subscribe(ApplicationStopped) {
        it.getKoin().close()
    }
}

private fun createClient() = HttpClient {
    install(ContentNegotiation) {
        json(Json {
            ignoreUnknownKeys = true

            encodeDefaults = true
            isLenient = true
            allowSpecialFloatingPointValues = true
            allowStructuredMapKeys = true
            prettyPrint = false
            useArrayPolymorphism = false
        })
    }
}
