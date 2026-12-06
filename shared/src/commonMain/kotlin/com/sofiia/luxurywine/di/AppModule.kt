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
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import com.sofiia.luxurywine.data.wines.AppWineRepository
import com.sofiia.luxurywine.data.wines.service.AppWineApiService
import com.sofiia.luxurywine.data.wines.service.WineApiService
import com.sofiia.luxurywine.domain.wines.WineRepository
import com.sofiia.luxurywine.domain.wines.create.CreateWineUseCase
import com.sofiia.luxurywine.domain.wines.edit.EditWineUseCase
import com.sofiia.luxurywine.domain.wines.obtain.ObtainWinesUseCase
import com.sofiia.luxurywine.domain.wines.remove.RemoveWineUseCase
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
    factoryOf(::CreateWineUseCase)
    factoryOf(::EditWineUseCase)
    factoryOf(::ObtainWinesUseCase)
    factoryOf(::RemoveWineUseCase)
    viewModelOf(::AppViewModel)
}
