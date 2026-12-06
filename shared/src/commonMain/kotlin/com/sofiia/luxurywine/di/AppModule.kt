package com.sofiia.luxurywine.di

import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.ContentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import org.koin.plugin.module.dsl.viewModel
import com.sofiia.luxurywine.data.wines.AppWineApiService
import com.sofiia.luxurywine.data.wines.WineApiService
import com.sofiia.luxurywine.domain.wines.AppWineRepository
import com.sofiia.luxurywine.domain.wines.WineRepository
import com.sofiia.luxurywine.presentation.AppViewModel

val networkModule = module {
    single {
        HttpClient {
            install(Logging) {
                level = LogLevel.ALL
                logger = object : Logger {
                    override fun log(message: String) {
                        println("KtorLogger: $message")
                    }
                }
            }
            install(ContentNegotiation) {
                val appJson = Json {
                    prettyPrint = true
                    isLenient = true
                    ignoreUnknownKeys = true
                }
                json(appJson)
                // каталог з raw.githubusercontent.com приходить як text/plain
                json(appJson, contentType = ContentType.Text.Plain)
            }
        }
    }

    singleOf(::AppWineApiService) { bind<WineApiService>() }
}
val appModule = module {
    includes(networkModule)
    singleOf(::AppWineRepository) { bind<WineRepository>() }
    viewModelOf(::AppViewModel)
}
