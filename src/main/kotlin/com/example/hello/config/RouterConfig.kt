package com.example.hello.config

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.reactive.function.server.RequestPredicates.*
import org.springframework.web.reactive.function.server.RouterFunction
import org.springframework.web.reactive.function.server.RouterFunctions
import org.springframework.web.reactive.function.server.ServerResponse

@Configuration
@ConditionalOnProperty(name = ["app.use-functional-routes"], havingValue = "true", matchIfMissing = false)
class RouterConfig {

    @Bean
    fun routes(): RouterFunction<ServerResponse> {
        return RouterFunctions
            // Health check route
            .route(
                GET("/health"),
                { ServerResponse.ok().bodyValue("Health OK") }
            )
            // Root route
            .andRoute(
                GET("/"),
                { ServerResponse.ok().bodyValue("Spring WebFlux Hello World Application is running!") }
            )
    }
}