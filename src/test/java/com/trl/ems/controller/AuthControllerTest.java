package com.trl.ems.controller;
import org.junit.jupiter.api.*;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MvcResult;

import com.trl.ems.BaseTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("🔐 AuthController Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AuthControllerTest extends BaseTest {

    // ==================== GET /login ====================
    
    @Test
    @Order(1)
    @DisplayName("GET /login - Should return 200 and login page")
    public void testLoginPageLoads() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Login")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("username")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("password")));

        System.out.println("✅ PASSED: GET /login returns login page");
    }

    // ==================== POST /login (Success) ====================
    
    @Test
    @Order(2)
    @DisplayName("POST /login - Valid credentials should redirect to dashboard")
    public void testSuccessfulLogin() throws Exception {
        MvcResult result = mockMvc.perform(post("/login")
                .param("username", "testadmin")
                .param("password", "test123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"))
                .andExpect(request().sessionAttribute("username", "testadmin"))
                .andExpect(request().sessionAttribute("role", "ADMIN"))
                .andReturn();

        // Verify session contains user data
        assertThat(result.getRequest().getSession().getAttribute("loggedInUser")).isNotNull();
        
        System.out.println("✅ PASSED: POST /login with valid credentials redirects to dashboard");
    }

    // ==================== POST /login (Wrong Password) ====================
    
    @Test
    @Order(3)
    @DisplayName("POST /login - Wrong password should show error")
    public void testLoginWithWrongPassword() throws Exception {
        mockMvc.perform(post("/login")
                .param("username", "testadmin")
                .param("password", "wrongpassword123"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(model().attributeExists("error"))
                .andExpect(model().attribute("error", "❌ Invalid username or password!"));

        System.out.println("✅ PASSED: POST /login with wrong password shows error");
    }

    // ==================== POST /login (Wrong Username) ====================
    
    @Test
    @Order(4)
    @DisplayName("POST /login - Non-existent username should show error")
    public void testLoginWithNonExistentUsername() throws Exception {
        mockMvc.perform(post("/login")
                .param("username", "nonexistentuser")
                .param("password", "anypassword"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(model().attributeExists("error"));

        System.out.println("✅ PASSED: POST /login with non-existent username shows error");
    }

    // ==================== POST /login (Empty Fields) ====================
    
    @Test
    @Order(5)
    @DisplayName("POST /login - Empty username should show error")
    public void testLoginWithEmptyUsername() throws Exception {
        mockMvc.perform(post("/login")
                .param("username", "")
                .param("password", "test123"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"))
                .andExpect(model().attributeExists("error"));

        System.out.println("✅ PASSED: POST /login with empty username shows error");
    }

    // ==================== GET /logout ====================

    @Test
    @Order(6)
    @DisplayName("GET /logout - Should invalidate session and redirect to login")
    public void testLogout() throws Exception {
        // First login
        MvcResult loginResult = mockMvc.perform(post("/login")
                .param("username", "testadmin")
                .param("password", "test123"))
                .andReturn();

        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession();

        // Then logout
        mockMvc.perform(get("/logout").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        System.out.println("✅ PASSED: GET /logout redirects to login page");
    }
}