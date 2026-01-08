package com.example.ktorscope

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform