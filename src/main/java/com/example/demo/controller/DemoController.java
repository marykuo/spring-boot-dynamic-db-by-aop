package com.example.demo.controller;

import com.example.demo.config.DataSource;
import com.example.demo.service.DemoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Change different database connection by environment parameter
 */
@RequiredArgsConstructor
@RestController
@Slf4j
public class DemoController {
    private final DemoService demoService;

    @GetMapping("/database")
    public String database() {
        return demoService.getCurrentDatabase();
    }

    @GetMapping("/user")
    public String user() {
        return demoService.getCurrentUser();
    }

}
