package com.sofiia.luxurywine

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform