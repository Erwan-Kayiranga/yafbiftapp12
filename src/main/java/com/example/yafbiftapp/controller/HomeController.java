package com.befit2.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "index";   // dashboard / welcome page
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
