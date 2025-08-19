package com.example.hello.gateway.filter

import com.example.hello.service.WasteTimeService

import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.cloud.gateway.filter.GatewayFilter
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory
import org.springframework.context.ApplicationContext
import org.springframework.stereotype.Component
import java.time.Duration
import kotlin.system.measureNanoTime

@Component
class WasteTimeGatewayFilterFactory(
   @Autowired val applicationContext: ApplicationContext
): AbstractGatewayFilterFactory<WasteTimeGatewayFilterFactory.Config>(Config::class.java) {
    private val logger = LoggerFactory.getLogger(WasteTimeGatewayFilterFactory::class.java)

    override fun apply(config: Config?): GatewayFilter {
        return GatewayFilter { exchange, chain ->
//            val wasteTimeService = applicationContext.getBean(WasteTimeService::class.java)
////            val someStuff = wasteTimeService.getMappings()
            val duration = Duration.ofNanos(
                measureNanoTime {
                    val wasteTimeService = applicationContext.getBean(WasteTimeService::class.java)
                    val someStuff = wasteTimeService.getMappings()
                    logger.info("got back response from service!")
                })
            logger.info("that took $duration nanoseconds")
            chain.filter(exchange)
        }
    }
    data class Config(
        var enabled: Boolean = true
    )
}