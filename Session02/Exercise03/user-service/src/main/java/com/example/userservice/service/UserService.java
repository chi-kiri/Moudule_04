package com.example.userservice.service;

import com.example.userservice.model.DatabaseInfo;
import com.example.userservice.model.User;
import com.example.userservice.repository.UserRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public List<User> findAll() {
        return repository.findAll();
    }

    public DatabaseInfo databaseInfo() {
        return repository.databaseInfo();
    }
}
