package com.trl.ems.controller;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.trl.ems.entity.User;
import com.trl.ems.service.UserService;

import java.util.Optional;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    // Login page
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    // Handle login form submission
    @PostMapping("/login")
    public String login(
            // 👇 value = "username" add pannunga
            @RequestParam(value = "username") String username,
            @RequestParam(value = "password") String password,
            HttpSession session,
            Model model) {

        Optional<User> userOpt = userService.authenticateUser(username, password);

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            
            // 🔑 Store user in session (Login successful!)
            session.setAttribute("loggedInUser", user);
            session.setAttribute("username", user.getUsername());
            session.setAttribute("role", user.getRole());
            
            return "redirect:/dashboard";
        } else {
            // Login failed
            model.addAttribute("error", "❌ Invalid username or password!");
            return "login";
        }
    }

    // Logout
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();  // Destroy session
        return "redirect:/login";
    }
}