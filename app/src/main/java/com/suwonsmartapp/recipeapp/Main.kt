package com.suwonsmartapp.recipeapp

import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

fun main(): Unit = runBlocking {
    launch {
        delay(1000L)
        println("World")
    }
    println("Hello")
}