package com.trl.ems.controller;
import org.junit.jupiter.api.*;

import com.trl.ems.BaseTest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("🏠 MainController Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class MainControllerTest extends BaseTest {

    // ==================== GET / ====================
    
    @Test
    @Order(1)
    @DisplayName("GET / - Should redirect to dashboard")
    public void testRootRedirectsToDashboard() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));

        System.out.println("✅ PASSED: GET / redirects to /dashboard");
    }

    // ==================== GET /dashboard ====================
    
    @Test
    @Order(2)
    @DisplayName("GET /dashboard - Should return dashboard page")
    public void testDashboardPageLoads() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Dashboard")));

        System.out.println("✅ PASSED: GET /dashboard returns dashboard page");
    }
}