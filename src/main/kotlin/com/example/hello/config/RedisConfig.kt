package com.example.hello.config

import io.lettuce.core.ClientOptions
import io.lettuce.core.TimeoutOptions
import io.lettuce.core.resource.ClientResources
import org.springframework.boot.autoconfigure.data.redis.RedisProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory
import org.springframework.data.redis.connection.RedisStandaloneConfiguration
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory
import org.springframework.data.redis.core.ReactiveRedisTemplate
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer
import org.springframework.data.redis.serializer.RedisSerializationContext
import org.springframework.data.redis.serializer.StringRedisSerializer
import java.time.Duration

@Configuration
class RedisConfig {

    @Bean
    @Primary
    fun lettuceClientOptions(): ClientOptions {
        return ClientOptions.builder()
            .publishOnScheduler(true)
            .build()
    }

    @Bean
    @Primary
    fun lettuceClientConfiguration(clientOptions: ClientOptions): LettuceClientConfiguration {
        return LettuceClientConfiguration.builder()
            .clientOptions(clientOptions)
            .build()
    }

    @Bean
    @Primary
    fun lettuceConnectionFactory(redisProperties: RedisProperties, clientConfig: LettuceClientConfiguration): ReactiveRedisConnectionFactory {
        val redisConfig = RedisStandaloneConfiguration(redisProperties.host, redisProperties.port)
        redisConfig.setPassword(redisProperties.password)
        redisConfig.setDatabase(redisProperties.database)

        val factory = LettuceConnectionFactory(redisConfig, clientConfig)
        factory.afterPropertiesSet()

        return factory
    }

    @Bean
    @Primary
    fun reactiveRedisTemplate(factory: ReactiveRedisConnectionFactory): ReactiveRedisTemplate<String, Any> {
        val keySerializer = StringRedisSerializer()
        val valueSerializer = GenericJackson2JsonRedisSerializer()
        val hashKeySerializer = StringRedisSerializer()
        val hashValueSerializer = GenericJackson2JsonRedisSerializer()

        val builder = RedisSerializationContext.newSerializationContext<String, Any>(keySerializer)
        val context = builder
            .value(valueSerializer)
            .hashKey(hashKeySerializer)
            .hashValue(hashValueSerializer)
            .build()

        return ReactiveRedisTemplate(factory, context)
    }
}