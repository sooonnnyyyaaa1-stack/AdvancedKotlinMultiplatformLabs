package com.sofiia.luxuryboutique.di

import org.koin.core.module.Module

/** Залежності, що створюються по-різному на кожній платформі (наприклад, KSafe). */
expect val platformModule: Module
