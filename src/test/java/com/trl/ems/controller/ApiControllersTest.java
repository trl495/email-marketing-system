package com.trl.ems.controller;
import org.junit.jupiter.api.*;
import org.springframework.http.MediaType;

import com.trl.ems.BaseTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("🔌 REST API Controller Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ApiControllersTest extends BaseTest {

    // ==================== POST /api/subscribers ====================
    
    @Test
    @Order(1)
    @DisplayName("POST /api/subscribers - Should create subscriber and return JSON")
    public void testApiCreateSubscriber() throws Exception {
        String jsonBody = """
                {
                    "name": "API Test User",
                    "email": "apiuser@test.com"
                }
                """;

        mockMvc.perform(post("/api/subscribers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("API Test User"))
                .andExpect(jsonPath("$.email").value("apiuser@test.com"))
                .andExpect(jsonPath("$.active").value(true));

        // Verify in database
        assertThat(subscriberRepository.findByEmail("apiuser@test.com")).isNotNull();

        System.out.println("✅ PASSED: POST /api/subscribers creates subscriber via API");
    }

    // ==================== POST /api/subscribers (Duplicate) ====================
    
    @Test
    @Order(2)
    @DisplayName("POST /api/subscribers - Duplicate email should return 400")
    public void testApiCreateDuplicateSubscriber() throws Exception {
        String jsonBody = """
                {
                    "name": "Duplicate User",
                    "email": "john@test.com"
                }
                """;

        mockMvc.perform(post("/api/subscribers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonBody))
                .andExpect(status().isBadRequest());

        System.out.println("✅ PASSED: POST /api/subscribers with duplicate email returns 400");
    }

    // ==================== GET /api/subscribers ====================
    
    @Test
    @Order(3)
    @DisplayName("GET /api/subscribers - Should return all subscribers as JSON")
    public void testApiGetAllSubscribers() throws Exception {
        mockMvc.perform(get("/api/subscribers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(3)));

        System.out.println("✅ PASSED: GET /api/subscribers returns subscriber list");
    }

    // ==================== POST /api/campaigns ====================
    
    @Test
    @Order(4)
    @DisplayName("POST /api/campaigns - Should create campaign and return JSON")
    public void testApiCreateCampaign() throws Exception {
        String jsonBody = """
                {
                    "name": "API Campaign",
                    "subject": "API Test Subject",
                    "content": "API Test Content"
                }
                """;

        mockMvc.perform(post("/api/campaigns")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("API Campaign"))
                .andExpect(jsonPath("$.subject").value("API Test Subject"));

        System.out.println("✅ PASSED: POST /api/campaigns creates campaign via API");
    }

    // ==================== GET /api/campaigns ====================
    
    @Test
    @Order(5)
    @DisplayName("GET /api/campaigns - Should return all campaigns as JSON")
    public void testApiGetAllCampaigns() throws Exception {
        mockMvc.perform(get("/api/campaigns"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));

        System.out.println("✅ PASSED: GET /api/campaigns returns campaign list");
    }
}