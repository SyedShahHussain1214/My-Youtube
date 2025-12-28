package com.ourgallery.adpcsshah.controller;

import com.ourgallery.adpcsshah.model.User;
import com.ourgallery.adpcsshah.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public String register(@RequestParam String username, @RequestParam String password) {
        if (userService.findByUsername(username) != null) {
            return "Username already exists!";
        }
        userService.registerUser(username, password);
        return "User registered successfully!";
    }
}
