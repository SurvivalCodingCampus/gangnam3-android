package com.suwonsmartapp.recipeapp

import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Test

class MainTest {
    @Test
    fun printsHello() = runBlocking {
        launch {
            delay(1000L)
            println("World")
        }
        println("Hello")
    }

    @Test
    fun main(): Unit = runBlocking {
        println(1)
        val job: Job = launch {
            delay(1000L)
            println(2)
        }
        job.join()
        println(3)
    }
}