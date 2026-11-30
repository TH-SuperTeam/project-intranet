package com.superteam.intranet.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(origins="http://localhost:5173")
public class TestController {
    // Kontrollerar att backendens API svarar.
    @GetMapping("/api/test")
    public String testConnection(){
        return "Hej från backend!";
    }
}
