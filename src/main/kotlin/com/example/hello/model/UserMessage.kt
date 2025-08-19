package com.example.hello.model

import com.fasterxml.jackson.annotation.JsonProperty

data class UserMessage(
    @JsonProperty("name")
    val name: String,
    @JsonProperty("message")
    val message: String
)

data class HelloResponse(
    @JsonProperty("response")
    val response: String
)