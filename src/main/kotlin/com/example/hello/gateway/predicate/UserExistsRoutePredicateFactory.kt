package com.example.hello.gateway.predicate

import com.example.hello.model.UserMessage
import com.fasterxml.jackson.databind.ObjectMapper
import org.slf4j.LoggerFactory
import org.springframework.cloud.gateway.handler.AsyncPredicate
import org.springframework.cloud.gateway.handler.predicate.AbstractRoutePredicateFactory
import org.springframework.core.io.buffer.DataBuffer
import org.springframework.core.io.buffer.DataBufferUtils
import org.springframework.data.redis.core.ReactiveRedisTemplate
import org.springframework.http.server.reactive.ServerHttpRequest
import org.springframework.http.server.reactive.ServerHttpRequestDecorator
import org.springframework.stereotype.Component
import org.springframework.web.server.ServerWebExchange
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import java.nio.charset.StandardCharsets
import java.util.function.Predicate

@Component
class UserExistsRoutePredicateFactory(
    private val redisTemplate: ReactiveRedisTemplate<String, Any>,
    private val objectMapper: ObjectMapper
) : AbstractRoutePredicateFactory<UserExistsRoutePredicateFactory.Config>(Config::class.java) {

    private val logger = LoggerFactory.getLogger(UserExistsRoutePredicateFactory::class.java)

    override fun apply(config: Config): Predicate<ServerWebExchange> {
       throw UnsupportedOperationException("UserExistsRoutePredicateFactory is only async")
    }

    override fun applyAsync(config: Config): AsyncPredicate<ServerWebExchange> {
        return AsyncPredicate<ServerWebExchange> { exchange ->
            logger.info(
                "UserExists async predicate called for: {} {}",
                exchange.request.method,
                exchange.request.path
            )

            val request = exchange.request

            if (request.headers.contentType?.toString()?.contains("application/json") == true) {
                // Check if user data is already cached from a previous call
                val cachedUserMessage = exchange.getAttribute<UserMessage>("cachedUserMessage")
                val cachedUserName = exchange.getAttribute<String>("cachedUserName")
                
                if (cachedUserMessage != null) {
                    // Use cached user message
                    logger.debug("Using cached user message for: ${cachedUserMessage.name}")
                    checkUserInRedis(cachedUserMessage.name, exchange, config)
                } else if (cachedUserName != null) {
                    // Use cached user name
                    logger.debug("Using cached user name: $cachedUserName")
                    checkUserInRedis(cachedUserName, exchange, config)
                } else {
                    // Read the request body and cache user info without interfering with Spring Cloud Gateway's caching
                    DataBufferUtils.join(request.body)
                        .switchIfEmpty(Mono.empty())
                        .flatMap { dataBuffer ->
                            val bytes = ByteArray(dataBuffer.readableByteCount())
                            dataBuffer.read(bytes)
                            val bodyString = String(bytes, StandardCharsets.UTF_8)
                            
                            logger.debug("Reading request body: $bodyString")
                            
                            // Create a new request decorator that provides the cached body
                            val cachedRequest = object : ServerHttpRequestDecorator(request) {
                                override fun getBody(): Flux<DataBuffer> {
                                    return Flux.just(exchange.response.bufferFactory().wrap(bodyString.toByteArray()))
                                }
                            }
                            
                            // Update the exchange with the cached request
                            val mutatedExchange = exchange.mutate().request(cachedRequest).build()
                            
                            // Copy attributes to the new exchange
                            exchange.attributes.forEach { (key, value) ->
                                mutatedExchange.attributes[key] = value
                            }
                            
                            DataBufferUtils.release(dataBuffer)
                            processUserFromBody(bodyString, mutatedExchange, config)
                        }
                        .switchIfEmpty(Mono.defer {
                            logger.warn("Request body is empty")
                            exchange.attributes["cachedUserName"] = "unknown"
                            exchange.attributes["userExists"] = false
                            Mono.just(!config.exists)
                        })
                }
            } else {
                logger.debug("Non-JSON request, defaulting to false")
                exchange.attributes["cachedUserName"] = "unknown"
                exchange.attributes["userExists"] = false
                Mono.just(!config.exists)
            }
        }
    }

    private fun checkUserInRedis(userName: String, exchange: ServerWebExchange, config: Config): Mono<Boolean> {
        val userKey = "user:$userName"
        
        return redisTemplate.opsForHash<String, Any>().get(userKey, userName)
            .doOnCancel { logger.warn("redis get $userName is cancelled") }
            .mapNotNull { user ->
                val exists = user != null
                exchange.attributes["userExists"] = exists
                logger.debug("User $userName exists in Redis: $exists, config.exists: ${config.exists}")
                
                if (config.exists) exists else !exists
            }
            .switchIfEmpty(Mono.fromSupplier {
                exchange.attributes["userExists"] = false
                logger.debug("User $userName not found in Redis, config.exists: ${config.exists}")
                !config.exists
            })
//            .onErrorReturn(!config.exists)
    }

    private fun processUserFromBody(bodyString: String, exchange: ServerWebExchange, config: Config): Mono<Boolean> {
        return try {
            if (bodyString.isNotEmpty()) {
                val userMessage = objectMapper.readValue(bodyString, UserMessage::class.java)
                val userKey = "user:${userMessage.name}"

                logger.debug("Checking Redis for user: ${userMessage.name}")

                // Store user info in exchange attributes for filters to use (avoid Spring Cloud Gateway's cached body attributes)
                exchange.attributes["cachedUserName"] = userMessage.name
                exchange.attributes["cachedUserMessage"] = userMessage
                exchange.attributes["userRequestBody"] = bodyString  // Use custom attribute name

                // Check Redis using hash operations
                redisTemplate.opsForHash<String, Any>().hasKey(userKey, "name")
                    .map { exists ->
                        exchange.attributes["userExists"] = exists
                        logger.debug("User ${userMessage.name} exists in Redis: $exists, config.exists: ${config.exists}")
                        
                        if (config.exists) exists else !exists
                    }
                    .switchIfEmpty(Mono.fromSupplier {
                        exchange.attributes["userExists"] = false
                        logger.debug("User ${userMessage.name} not found in Redis, config.exists: ${config.exists}")
                        !config.exists
                    })
                    .onErrorReturn(!config.exists)
            } else {
                logger.warn("Request body is empty after reading")
                exchange.attributes["cachedUserName"] = "unknown"
                exchange.attributes["userExists"] = false
                Mono.just(!config.exists)
            }
        } catch (e: Exception) {
            logger.error("Error parsing request body as UserMessage: $bodyString", e)
            exchange.attributes["cachedUserName"] = "unknown"
            exchange.attributes["userExists"] = false
            Mono.just(!config.exists)
        }
    }

    data class Config(
        var exists: Boolean = true
    )

    override fun shortcutFieldOrder(): List<String> {
        return listOf("exists")
    }
}