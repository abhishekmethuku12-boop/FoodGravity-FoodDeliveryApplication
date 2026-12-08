package com.foodgravity.customer.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/test")
public class TestController {

    @GetMapping("/protected")
    public Map<String, String> protectedEndpoint() {

        return Map.of(
            "success", "true",
            "message", "JWT authentication successful. You accessed a protected API."
        );
    }
}