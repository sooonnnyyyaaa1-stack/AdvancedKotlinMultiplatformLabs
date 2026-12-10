package com.sofiia.luxuryboutique.di

import eu.anifantakis.lib.ksafe.KSafe
import eu.anifantakis.lib.ksafe.KSafeConfig
import org.koin.dsl.module
import java.io.File

// На комп'ютері дані зберігаються в окремій папці застосунку з власним простором імен
actual val platformModule = module {
    single {
        KSafe(
            baseDir = File(System.getProperty("user.home"), ".luxury_boutique"),
            config = KSafeConfig(appNamespace = "com.sofiia.luxuryboutique"),
        )
    }
}
