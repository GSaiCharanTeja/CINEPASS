package com.klu.demo.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @GetMapping("/profile")
    public String profile(Authentication authentication) {

        return "Welcome " + authentication.getName();
    }

    @GetMapping("/test")
    public String test() {

        return "User Service is working";
    }
}