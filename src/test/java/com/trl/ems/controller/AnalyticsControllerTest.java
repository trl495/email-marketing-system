package com.trl.ems.controller;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;

import com.trl.ems.BaseTest;
import com.trl.ems.entity.EmailLog;
import com.trl.ems.repository.EmailLogRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("📊 AnalyticsController Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AnalyticsControllerTest extends BaseTest {

    @Autowired
    private EmailLogRepository emailLogRepository;

    @BeforeEach
    public void analyticsSetUp() {
        // Create sample email logs
        EmailLog log1 = new EmailLog(1L, 1L, "SENT");
        EmailLog log2 = new EmailLog(1L, 2L, "SENT");
        EmailLog log3 = new EmailLog(1L, 3L, "FAILED");
        
        emailLogRepository.save(log1);
        emailLogRepository.save(log2);
        emailLogRepository.save(log3);
    }

    // ==================== GET /analytics ====================
    
    @Test
    @Order(1)
    @DisplayName("GET /analytics - Should return analytics dashboard with stats")
    public void testAnalyticsPageLoads() throws Exception {
        mockMvc.perform(get("/analytics"))
                .andExpect(status().isOk())
                .andExpect(view().name("analytics"))
                .andExpect(model().attributeExists("totalSent"))
                .andExpect(model().attributeExists("totalFailed"))
                .andExpect(model().attributeExists("totalLogs"));

        System.out.println("✅ PASSED: GET /analytics returns analytics dashboard");
    }

    // ==================== GET /analytics (Verify Counts) ====================
    
    @Test
    @Order(2)
    @DisplayName("GET /analytics - Should show correct email counts")
    public void testAnalyticsCorrectCounts() throws Exception {
        mockMvc.perform(get("/analytics"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("totalSent", 2L))
                .andExpect(model().attribute("totalFailed", 1L))
                .andExpect(model().attribute("totalLogs", 3L));

        System.out.println("✅ PASSED: GET /analytics shows correct counts (2 SENT, 1 FAILED)");
    }

    // ==================== GET /analytics/stats (HTMX Endpoint) ====================
    
    @Test
    @Order(3)
    @DisplayName("GET /analytics/stats - Should return stats fragment for HTMX")
    public void testAnalyticsStatsEndpoint() throws Exception {
        mockMvc.perform(get("/analytics/stats"))
                .andExpect(status().isOk())
                .andExpect(view().name("analytics :: .cards"))
                .andExpect(model().attributeExists("totalSent"))
                .andExpect(model().attributeExists("totalFailed"))
                .andExpect(model().attributeExists("totalLogs"));

        System.out.println("✅ PASSED: GET /analytics/stats returns HTMX fragment");
    }

    // ==================== GET /analytics (Empty Data) ====================
    
    @Test
    @Order(4)
    @DisplayName("GET /analytics - Should handle empty data gracefully")
    public void testAnalyticsWithNoData() throws Exception {
        emailLogRepository.deleteAll();

        mockMvc.perform(get("/analytics"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("totalSent", 0L))
                .andExpect(model().attribute("totalFailed", 0L))
                .andExpect(model().attribute("totalLogs", 0L));

        System.out.println("✅ PASSED: GET /analytics handles empty data correctly");
    }
}