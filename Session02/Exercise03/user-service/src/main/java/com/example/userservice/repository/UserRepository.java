package com.example.userservice.repository;

import com.example.userservice.model.DatabaseInfo;
import com.example.userservice.model.User;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepository {
    private final JdbcTemplate jdbc;

    public UserRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<User> findAll() {
        return jdbc.query("SELECT id, username, email FROM users ORDER BY id",
            (rs, rowNum) -> new User(rs.getLong("id"), rs.getString("username"), rs.getString("email")));
    }

    public DatabaseInfo databaseInfo() {
        return jdbc.queryForObject("SELECT current_database(), current_user",
            (rs, rowNum) -> new DatabaseInfo(rs.getString(1), rs.getString(2)));
    }
}
