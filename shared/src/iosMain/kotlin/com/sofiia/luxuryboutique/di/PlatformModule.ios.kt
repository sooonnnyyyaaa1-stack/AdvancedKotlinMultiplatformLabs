package com.sofiia.luxuryboutique.di

import eu.anifantakis.lib.ksafe.KSafe
import org.koin.dsl.module

// На iOS KSafe зберігає ключі шифрування в Keychain
actual val platformModule = module {
    single { KSafe() }
}
