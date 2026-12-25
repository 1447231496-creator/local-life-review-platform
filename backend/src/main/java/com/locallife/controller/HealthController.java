package com.locallife.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 第 1 课用的检查接口：
 * 浏览器访问 http://localhost:8080/api/health，
 * 能看到后端和 MySQL 都正常，就说明环境彻底跑通了。
 */
@RestController
@RequestMapping("/api")
public class HealthController {

    private final JdbcTemplate jdbcTemplate;

    public HealthController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("status", "UP");
        result.put("app", "local-life-backend");
        result.put("time", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));

        try {
            result.put("databaseConnected", true);
            result.put("mysqlVersion", jdbcTemplate.queryForObject("SELECT VERSION()", String.class));
            result.put("databaseName", jdbcTemplate.queryForObject("SELECT DATABASE()", String.class));
        } catch (Exception e) {
            result.put("databaseConnected", false);
            result.put("error", e.getMessage());
        }
        return result;
    }
}
