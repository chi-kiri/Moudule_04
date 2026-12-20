package com.example.pharmacyservice.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class BranchStartupLogger implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(BranchStartupLogger.class);
    private final JdbcTemplate jdbcTemplate;
    private final String branchName;
    private final String hotline;

    public BranchStartupLogger(JdbcTemplate jdbcTemplate,
                               @Value("${app.branch-name}") String branchName,
                               @Value("${app.hotline}") String hotline) {
        this.jdbcTemplate = jdbcTemplate;
        this.branchName = branchName;
        this.hotline = hotline;
    }

    @Override
    public void run(ApplicationArguments args) {
        String database = jdbcTemplate.queryForObject("SELECT current_database()", String.class);
        log.info("Tên chi nhánh: {}", branchName);
        log.info("Hotline: {}", hotline);
        log.info("Đã kết nối PostgreSQL: {}", database);
    }
}
