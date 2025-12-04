package com.employee.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "fintechClient", url = "${external.fintech.url}")
public interface FintechClient {
    @GetMapping
    String getRates();
}

