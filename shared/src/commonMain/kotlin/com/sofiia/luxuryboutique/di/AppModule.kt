package com.sofiia.luxuryboutique.di

import co.touchlab.kermit.Logger as KermitLogger
import com.russhwolf.settings.Settings
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import com.sofiia.luxuryboutique.data.local.preferences.AppPreferencesRepository
import com.sofiia.luxuryboutique.data.security.AppSecureStorage
import com.sofiia.luxuryboutique.data.security.SecureStorage
import com.sofiia.luxuryboutique.data.products.AppProductRepository
import com.sofiia.luxuryboutique.data.products.service.AppProductApiService
import com.sofiia.luxuryboutique.data.products.service.ProductApiService
import com.sofiia.luxuryboutique.domain.onboarding.IsOnboardingPassedUseCase
import com.sofiia.luxuryboutique.domain.onboarding.MarkOnboardingPassedUseCase
import com.sofiia.luxuryboutique.domain.preferences.PreferencesRepository
import com.sofiia.luxuryboutique.domain.products.ProductRepository
import com.sofiia.luxuryboutique.domain.products.create.CreateProductUseCase
import com.sofiia.luxuryboutique.domain.products.edit.EditProductUseCase
import com.sofiia.luxuryboutique.domain.products.obtain.ObtainProductsUseCase
import com.sofiia.luxuryboutique.domain.products.remove.RemoveProductUseCase
import com.sofiia.luxuryboutique.domain.settings.ObtainSelectedCategoryUseCase
import com.sofiia.luxuryboutique.domain.settings.RegisterVisitUseCase
import com.sofiia.luxuryboutique.domain.settings.SaveSelectedCategoryUseCase
import com.sofiia.luxuryboutique.presentation.AppViewModel
import com.sofiia.luxuryboutique.presentation.catalog.CatalogViewModel
import com.sofiia.luxuryboutique.presentation.login.LoginViewModel
import com.sofiia.luxuryboutique.presentation.onboarding.OnboardingViewModel

val secureModule = module {
    // Токени зберігаються зашифрованими за допомогою KSafe
    singleOf(::AppSecureStorage) { bind<SecureStorage>() }
}

val networkModule = module {
    single {
        HttpClient {
            install(Logging) {
                level = LogLevel.INFO
                // Логи мережі виводимо через Kermit
                logger = object : Logger {
                    override fun log(message: String) {
                        KermitLogger.withTag("Ktor").d { message }
                    }
                }
            }
            install(ContentNegotiation) {
                json(Json {
                    prettyPrint = true
                    isLenient = true
                    ignoreUnknownKeys = true
                })
            }
        }
    }
    singleOf(::AppProductApiService) { bind<ProductApiService>() }
}

val dataModule = module {
    // multiplatform-settings: без аргументів обирає сховище платформи
    // (SharedPreferences на Android, NSUserDefaults на iOS, Preferences на JVM, localStorage у вебі)
    single<Settings> { Settings() }
    singleOf(::AppPreferencesRepository) { bind<PreferencesRepository>() }
    singleOf(::AppProductRepository) { bind<ProductRepository>() }
}

val domainModule = module {
    factoryOf(::ObtainProductsUseCase)
    factoryOf(::CreateProductUseCase)
    factoryOf(::EditProductUseCase)
    factoryOf(::RemoveProductUseCase)
    factoryOf(::IsOnboardingPassedUseCase)
    factoryOf(::MarkOnboardingPassedUseCase)
    factoryOf(::ObtainSelectedCategoryUseCase)
    factoryOf(::SaveSelectedCategoryUseCase)
    factoryOf(::RegisterVisitUseCase)
}

val appModule = module {
    includes(platformModule, secureModule, networkModule, dataModule, domainModule)
    viewModelOf(::AppViewModel)
    viewModelOf(::OnboardingViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::CatalogViewModel)
}
