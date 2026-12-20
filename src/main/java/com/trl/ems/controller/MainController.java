package com.trl.ems.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MainController {

	@GetMapping("/")
    public String home() {
        return "redirect:/dashboard";  // Interceptor will redirect to login if not authenticated
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "dashboard";
    }

}