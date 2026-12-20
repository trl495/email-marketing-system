package com.trl.ems.controller;
import org.junit.jupiter.api.*;

import com.trl.ems.BaseTest;
import com.trl.ems.entity.Subscriber;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("👥 SubscriberUIController Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class SubscriberUIControllerTest extends BaseTest {

    // ==================== GET /subscribers ====================
    
    @Test
    @Order(1)
    @DisplayName("GET /subscribers - Should return subscribers page with pagination")
    public void testSubscribersPageLoads() throws Exception {
        mockMvc.perform(get("/subscribers"))
                .andExpect(status().isOk())
                .andExpect(view().name("subscribers"))
                .andExpect(model().attributeExists("subscribers"))
                .andExpect(model().attributeExists("currentPage"))
                .andExpect(model().attributeExists("totalPages"))
                .andExpect(model().attributeExists("totalItems"))
                .andExpect(model().attributeExists("size"))
                .andExpect(model().attributeExists("subscriber"));

        System.out.println("✅ PASSED: GET /subscribers returns subscribers page");
    }

    // ==================== GET /subscribers?page=0&size=2 ====================
    
    @Test
    @Order(2)
    @DisplayName("GET /subscribers with pagination - Should return 2 records per page")
    public void testSubscribersPagination() throws Exception {
        mockMvc.perform(get("/subscribers")
                .param("page", "0")
                .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(view().name("subscribers"))
                .andExpect(model().attribute("size", 2))
                .andExpect(model().attribute("currentPage", 0));

        System.out.println("✅ PASSED: GET /subscribers with pagination works correctly");
    }

    // ==================== GET /subscribers?page=1 ====================
    
    @Test
    @Order(3)
    @DisplayName("GET /subscribers page 1 - Should return second page")
    public void testSubscribersSecondPage() throws Exception {
        mockMvc.perform(get("/subscribers")
                .param("page", "1")
                .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("currentPage", 1));

        System.out.println("✅ PASSED: GET /subscribers page 1 works correctly");
    }

    // ==================== POST /subscribers/add ====================
    
    @Test
    @Order(4)
    @DisplayName("POST /subscribers/add - Should add new subscriber and redirect")
    public void testAddSubscriber() throws Exception {
        mockMvc.perform(post("/subscribers/add")
                .param("name", "New Test User")
                .param("email", "newuser@test.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/subscribers"));

        // Verify in database
        Subscriber saved = subscriberRepository.findByEmail("newuser@test.com");
        assertThat(saved).isNotNull();
        assertThat(saved.getName()).isEqualTo("New Test User");
        assertThat(saved.isActive()).isTrue();

        System.out.println("✅ PASSED: POST /subscribers/add creates new subscriber in DB");
    }

    // ==================== POST /subscribers/add (Duplicate Email) ====================
    
    @Test
    @Order(5)
    @DisplayName("POST /subscribers/add - Duplicate email should not create new record")
    public void testAddDuplicateSubscriber() throws Exception {
        long countBefore = subscriberRepository.count();

        mockMvc.perform(post("/subscribers/add")
                .param("name", "Duplicate User")
                .param("email", "john@test.com"))  // Already exists
                .andExpect(status().is3xxRedirection());

        long countAfter = subscriberRepository.count();
        assertThat(countAfter).isEqualTo(countBefore);  // Count should not change

        System.out.println("✅ PASSED: POST /subscribers/add with duplicate email does not create record");
    }

    // ==================== POST /subscribers/add (Empty Name) ====================
    
    @Test
    @Order(6)
    @DisplayName("POST /subscribers/add - Empty name should handle gracefully")
    public void testAddSubscriberWithEmptyName() throws Exception {
        mockMvc.perform(post("/subscribers/add")
                .param("name", "")
                .param("email", "emptyname@test.com"))
                .andExpect(status().is3xxRedirection());

        System.out.println("✅ PASSED: POST /subscribers/add with empty name handled");
    }
}