package com.example.newsapp

import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import org.junit.Test
import kotlin.system.measureTimeMillis

class CoroutineTest {

    @Test
    fun testVirtualTime() = runTest {
        val executionTime = measureTimeMillis {
            println("Start")

            delay(10000)

            println("Finish")
        }

        println("Execution time: $executionTime ms")
    }
}