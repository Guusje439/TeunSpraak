package com.guusje.teun_spraak

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
