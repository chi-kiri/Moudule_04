package com.example.userservice.controller;

import com.example.userservice.model.DatabaseInfo;
import com.example.userservice.model.User;
import com.example.userservice.service.UserService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @GetMapping
    public List<User> getAll() {
        return service.findAll();
    }

    @GetMapping("/db-check")
    public DatabaseInfo databaseInfo() {
        return service.databaseInfo();
    }
}
