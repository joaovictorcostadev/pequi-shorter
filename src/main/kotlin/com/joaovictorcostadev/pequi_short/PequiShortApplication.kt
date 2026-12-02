package com.joaovictorcostadev.pequi_short

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.cache.annotation.EnableCaching

@SpringBootApplication
class PequiShortApplication

fun main(args: Array<String>) {
	runApplication<PequiShortApplication>(*args)
}
