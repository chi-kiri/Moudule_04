package com.example.inventoryservice.repository;

import com.example.inventoryservice.model.DatabaseInfo;
import com.example.inventoryservice.model.Product;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ProductRepository {
    private final JdbcTemplate jdbc;

    public ProductRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Product> findAll() {
        return jdbc.query("SELECT id, name, stock_quantity FROM products ORDER BY id",
            (rs, rowNum) -> new Product(rs.getLong("id"), rs.getString("name"),
                rs.getInt("stock_quantity")));
    }

    public DatabaseInfo databaseInfo() {
        return jdbc.queryForObject("SELECT current_database(), current_user",
            (rs, rowNum) -> new DatabaseInfo(rs.getString(1), rs.getString(2)));
    }
}
