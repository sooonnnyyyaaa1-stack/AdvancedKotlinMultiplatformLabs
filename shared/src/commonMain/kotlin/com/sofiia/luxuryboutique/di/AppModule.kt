package com.sofiia.luxuryboutique.di

import co.touchlab.kermit.Logger as KermitLogger
import com.russhwolf.settings.Settings
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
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
import org.koin.core.qualifier.named
import org.koin.dsl.module
import com.sofiia.luxuryboutique.data.auth.AppAuthRepository
import com.sofiia.luxuryboutique.data.auth.service.AppAuthApiService
import com.sofiia.luxuryboutique.data.auth.service.AuthApiService
import com.sofiia.luxuryboutique.data.common.Result
import com.sofiia.luxuryboutique.data.local.preferences.AppPreferencesRepository
import com.sofiia.luxuryboutique.data.security.AppSecureStorage
import com.sofiia.luxuryboutique.data.security.SecureStorage
import com.sofiia.luxuryboutique.data.products.AppProductRepository
import com.sofiia.luxuryboutique.data.products.service.AppProductApiService
import com.sofiia.luxuryboutique.data.products.service.ProductApiService
import com.sofiia.luxuryboutique.domain.auth.AuthRepository
import com.sofiia.luxuryboutique.domain.auth.login.LoginUseCase
import com.sofiia.luxuryboutique.domain.auth.logout.LogoutUseCase
import com.sofiia.luxuryboutique.domain.auth.session.IsAuthorizedUseCase
import com.sofiia.luxuryboutique.domain.auth.session.ObserveSessionExpiredUseCase
import com.sofiia.luxuryboutique.domain.auth.user.ObtainCurrentUserUseCase
import com.sofiia.luxuryboutique.domain.onboarding.IsOnboardingPassedUseCase
import com.sofiia.luxuryboutique.domain.onboarding.MarkOnboardingPassedUseCase
import com.sofiia.luxuryboutique.domain.preferences.PreferencesRepository
import com.sofiia.luxuryboutique.domain.products.ProductRepository
import com.sofiia.luxuryboutique.domain.products.create.CreateProductUseCase
import com.sofiia.luxuryboutique.domain.products.edit.EditProductUseCase
import com.sofiia.luxuryboutique.domain.products.obtain.ObtainProductsPageUseCase
import com.sofiia.luxuryboutique.domain.products.obtain.ObtainProductsUseCase
import com.sofiia.luxuryboutique.domain.products.remove.RemoveProductUseCase
import com.sofiia.luxuryboutique.domain.settings.ObtainSelectedCategoryUseCase
import com.sofiia.luxuryboutique.domain.settings.RegisterVisitUseCase
import com.sofiia.luxuryboutique.domain.settings.SaveSelectedCategoryUseCase
import com.sofiia.luxuryboutique.presentation.AppViewModel
import com.sofiia.luxuryboutique.presentation.catalog.CatalogViewModel
import com.sofiia.luxuryboutique.presentation.home.HomeViewModel
import com.sofiia.luxuryboutique.presentation.login.LoginViewModel
import com.sofiia.luxuryboutique.presentation.onboarding.OnboardingViewModel

val secureModule = module {
    // Токени зберігаються зашифрованими за допомогою KSafe
    singleOf(::AppSecureStorage) { bind<SecureStorage>() }
}

/** Назва окремого клієнта для входу й оновлення токенів (без автоматичної авторизації). */
internal const val AUTH_CLIENT = "authClient"

/** Спільні налаштування для всіх HTTP-клієнтів: логування через Kermit і JSON. */
private fun HttpClientConfig<*>.installCommonPlugins(tag: String) {
    install(Logging) {
        level = LogLevel.INFO
        // Логи мережі виводимо через Kermit
        logger = object : Logger {
            override fun log(message: String) {
                KermitLogger.withTag(tag).d { message }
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

val networkModule = module {
    // Клієнт для входу та оновлення токенів
    single(named(AUTH_CLIENT)) {
        HttpClient {
            installCommonPlugins("Ktor-Auth")
        }
    }
    // Основний клієнт для всіх інших запитів: сам додає access-токен
    // і сам оновлює токени, коли сервер відповідає 401 (токен прострочено)
    single {
        val secureStorage: SecureStorage = get()
        HttpClient {
            installCommonPlugins("Ktor")
            install(Auth) {
                bearer {
                    // Звідки взяти токени для заголовка Authorization: Bearer <token>
                    loadTokens {
                        val accessToken = secureStorage.getAccessToken()
                        if (accessToken.isEmpty()) {
                            null // користувач не авторизований — запит іде без токена
                        } else {
                            BearerTokens(accessToken, secureStorage.getRefreshToken())
                        }
                    }
                    // Викликається автоматично після відповіді 401
                    refreshTokens {
                        KermitLogger.withTag("Ktor-Auth").i { "Access token expired, refreshing…" }
                        val authRepository: AuthRepository = get()
                        when (authRepository.refreshTokens()) {
                            is Result.Success -> BearerTokens(
                                accessToken = secureStorage.getAccessToken(),
                                refreshToken = secureStorage.getRefreshToken(),
                            )
                            // Не вдалося — репозиторій уже завершив сесію
                            is Result.Failure -> null
                        }
                    }
                    // Додаємо токен одразу, не чекаючи відповіді 401
                    sendWithoutRequest { request ->
                        request.url.host.endsWith("dummyjson.com")
                    }
                }
            }
        }
    }
    singleOf(::AppProductApiService) { bind<ProductApiService>() }
    single<AuthApiService> {
        AppAuthApiService(
            authClient = get(named(AUTH_CLIENT)),
            apiClient = get(),
        )
    }
}

val dataModule = module {
    // multiplatform-settings: без аргументів обирає сховище платформи
    // (SharedPreferences на Android, NSUserDefaults на iOS, Preferences на JVM, localStorage у вебі)
    single<Settings> { Settings() }
    singleOf(::AppPreferencesRepository) { bind<PreferencesRepository>() }
    singleOf(::AppProductRepository) { bind<ProductRepository>() }
    singleOf(::AppAuthRepository) { bind<AuthRepository>() }
}

val domainModule = module {
    factoryOf(::ObtainProductsUseCase)
    factoryOf(::ObtainProductsPageUseCase)
    factoryOf(::CreateProductUseCase)
    factoryOf(::EditProductUseCase)
    factoryOf(::RemoveProductUseCase)
    factoryOf(::IsOnboardingPassedUseCase)
    factoryOf(::MarkOnboardingPassedUseCase)
    factoryOf(::ObtainSelectedCategoryUseCase)
    factoryOf(::SaveSelectedCategoryUseCase)
    factoryOf(::RegisterVisitUseCase)
    factoryOf(::LoginUseCase)
    factoryOf(::LogoutUseCase)
    factoryOf(::IsAuthorizedUseCase)
    factoryOf(::ObserveSessionExpiredUseCase)
    factoryOf(::ObtainCurrentUserUseCase)
}

val appModule = module {
    includes(platformModule, secureModule, networkModule, dataModule, domainModule)
    viewModelOf(::AppViewModel)
    viewModelOf(::OnboardingViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::CatalogViewModel)
}
