package com.example.hello.service

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestMethod


@FeignClient(
    name = "WasteTimeService",
    url = "http://localhost:8081",
    configuration = [FeignConfiguration::class],
)
interface WasteTimeService {
    @RequestMapping(
        method = [RequestMethod.GET],
        value = ["/__admin/mappings"],
        consumes = ["application/json"],
        headers = ["Accept=application/json"],
    )
    fun getMappings(): Any
}