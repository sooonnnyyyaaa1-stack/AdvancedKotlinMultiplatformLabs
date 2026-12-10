package com.sofiia.luxuryboutique.di

import eu.anifantakis.lib.ksafe.KSafe
import org.koin.android.ext.koin.androidApplication
import org.koin.dsl.module

// На Android KSafe шифрує дані ключем з Android Keystore
actual val platformModule = module {
    single { KSafe(androidApplication()) }
}
