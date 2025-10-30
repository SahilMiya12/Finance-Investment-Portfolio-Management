package com.example.portfolio.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebController {
    
    @GetMapping("/")
    public String home() {
        return "redirect:/login.html";
    }
    
    @GetMapping("/login.html")
    public String login() {
        return "login";
    }
    
    @GetMapping("/register.html")
    public String register() {
        return "register";
    }
    
    @GetMapping("/dashboard.html")
    public String dashboard() {
        return "dashboard";
    }
    
    @GetMapping("/profile.html")
    public String profile() {
        return "profile";
    }
    
    @GetMapping("/assets.html")
    public String assets() {
        return "assets";
    }
    
    @GetMapping("/transactions.html")
    public String transactions() {
        return "transactions";
    }
    
    @GetMapping("/reports.html")
    public String reports() {
        return "reports";
    }
}