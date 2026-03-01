package com.tarot.core

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableAsync

@SpringBootApplication
@EnableAsync
class CoreApplication

fun main(args: Array<String>) {
    runApplication<com.tarot.core.CoreApplication>(*args)
}