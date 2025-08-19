package com.example.hello.service

import feign.codec.Decoder
import feign.codec.Encoder
import feign.jackson.JacksonDecoder
import feign.jackson.JacksonEncoder
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class FeignConfiguration {
    @Bean
    fun decoder(): Decoder {
        return JacksonDecoder()
    }

    @Bean
    fun encoder(): Encoder {
        return JacksonEncoder()
    }
}