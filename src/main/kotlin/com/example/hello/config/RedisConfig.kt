package com.example.hello.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory
import org.springframework.data.redis.connection.RedisConnectionFactory
import org.springframework.data.redis.core.ReactiveRedisTemplate
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer
import org.springframework.data.redis.serializer.RedisSerializationContext
import org.springframework.data.redis.serializer.StringRedisSerializer

@Configuration
class RedisConfig {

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

    @Bean
    @Primary
    fun redisTemplate(connectionFactory: RedisConnectionFactory,): RedisTemplate<String, Any> {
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
        val template = RedisTemplate<String, Any>()
        template.connectionFactory = connectionFactory
        return template
    }
}