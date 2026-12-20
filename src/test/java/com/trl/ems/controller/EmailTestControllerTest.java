package com.trl.ems.controller;
import org.junit.jupiter.api.*;

import com.trl.ems.BaseTest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("📧 EmailTestController Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class EmailTestControllerTest extends BaseTest {

    // ==================== GET /test-email ====================
    
    @Test
    @Order(1)
    @DisplayName("GET /test-email - Should send test email and return success message")
    public void testSendTestEmail() throws Exception {
        mockMvc.perform(get("/test-email")
                .param("to", "testrecipient@test.com"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Email sent successfully")));

        System.out.println("✅ PASSED: GET /test-email sends email successfully");
    }

    // ==================== GET /test-email (Missing 'to' param) ====================
    
    @Test
    @Order(2)
    @DisplayName("GET /test-email - Missing 'to' parameter should return 400")
    public void testSendTestEmailWithoutToParam() throws Exception {
        mockMvc.perform(get("/test-email"))
                .andExpect(status().isBadRequest());

        System.out.println("✅ PASSED: GET /test-email without 'to' param returns 400");
    }
}