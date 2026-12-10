package com.sofiia.luxuryboutique.di

import eu.anifantakis.lib.ksafe.KSafe
import org.koin.dsl.module

// У браузері KSafe шифрує дані за допомогою WebCrypto
actual val platformModule = module {
    single { KSafe() }
}
