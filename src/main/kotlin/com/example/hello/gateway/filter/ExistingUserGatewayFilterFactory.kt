package com.example.hello.gateway.filter

import com.example.hello.model.HelloResponse
import com.example.hello.model.UserMessage
import com.fasterxml.jackson.databind.ObjectMapper
import org.slf4j.LoggerFactory
import org.springframework.cloud.gateway.filter.GatewayFilter
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory
import org.springframework.data.redis.core.ReactiveRedisTemplate
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import reactor.core.publisher.Mono
import java.time.Duration

@Component
class ExistingUserGatewayFilterFactory(
    private val redisTemplate: ReactiveRedisTemplate<String, Any>,
    private val objectMapper: ObjectMapper
) : AbstractGatewayFilterFactory<ExistingUserGatewayFilterFactory.Config>(Config::class.java) {

    private val logger = LoggerFactory.getLogger(ExistingUserGatewayFilterFactory::class.java)

    override fun apply(config: Config): GatewayFilter {
        return GatewayFilter { exchange, chain ->
            val userMessage = exchange.getAttribute<UserMessage>("cachedUserMessage")
            
            if (userMessage != null) {
                logger.debug("Processing existing user: ${userMessage.name}")
                
                val userKey = "user:${userMessage.name}"
                
                // Update user hash with current message for existing user
                val userHash: Map<String, Any> = mapOf(
                    "name" to userMessage.name,
                    "message" to userMessage.message,
                    "lastUpdated" to System.currentTimeMillis().toString()
                )
                
                redisTemplate.opsForHash<String, Any>().putAll(userKey, userHash)
                    .then(redisTemplate.expire(userKey, Duration.ofHours(24)))
                    .then(Mono.defer {
                        val response = HelloResponse("Hello ${userMessage.name}! Welcome back")
                        val responseBody = objectMapper.writeValueAsString(response)
                        
                        val httpResponse = exchange.response
                        httpResponse.statusCode = HttpStatus.OK
                        httpResponse.headers.contentType = MediaType.APPLICATION_JSON
                        
                        val buffer = httpResponse.bufferFactory().wrap(responseBody.toByteArray())
                        httpResponse.writeWith(Mono.just(buffer))
                    })
            } else {
                // Continue with the filter chain if no cached user message
                chain.filter(exchange)
            }
        }
    }

    data class Config(
        var enabled: Boolean = true
    )
}