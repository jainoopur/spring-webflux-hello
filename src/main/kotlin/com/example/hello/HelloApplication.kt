package com.example.hello

import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.cloud.openfeign.EnableFeignClients
import org.springframework.scheduling.annotation.EnableScheduling
import reactor.blockhound.BlockHound
import reactor.core.scheduler.ReactorBlockHoundIntegration

@EnableFeignClients
@EnableScheduling
@SpringBootApplication
class HelloApplication

fun main(args: Array<String>) {
    val logger = LoggerFactory.getLogger(HelloApplication::class.java)
//    val builder = BlockHound.builder()
//        .blockingMethodCallback { method ->
//            logger.warn("find blocking call in ${method.className} ${method.name}")
//        }
//        .with(ReactorBlockHoundIntegration())
//    builder.install()
    runApplication<HelloApplication>(*args)
}