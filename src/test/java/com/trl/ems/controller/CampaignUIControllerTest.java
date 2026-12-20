package com.trl.ems.controller;
import org.junit.jupiter.api.*;

import com.trl.ems.BaseTest;
import com.trl.ems.entity.Campaign;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("🚀 CampaignUIController Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CampaignUIControllerTest extends BaseTest {

    // ==================== GET /campaigns ====================
    
    @Test
    @Order(1)
    @DisplayName("GET /campaigns - Should return campaigns page with pagination")
    public void testCampaignsPageLoads() throws Exception {
        mockMvc.perform(get("/campaigns"))
                .andExpect(status().isOk())
                .andExpect(view().name("campaigns"))
                .andExpect(model().attributeExists("campaigns"))
                .andExpect(model().attributeExists("currentPage"))
                .andExpect(model().attributeExists("totalPages"))
                .andExpect(model().attributeExists("totalItems"))
                .andExpect(model().attributeExists("campaign"));

        System.out.println("✅ PASSED: GET /campaigns returns campaigns page");
    }

    // ==================== GET /campaigns with pagination ====================
    
    @Test
    @Order(2)
    @DisplayName("GET /campaigns with pagination - Should respect page size")
    public void testCampaignsPagination() throws Exception {
        mockMvc.perform(get("/campaigns")
                .param("page", "0")
                .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("size", 5))
                .andExpect(model().attribute("currentPage", 0));

        System.out.println("✅ PASSED: GET /campaigns with pagination works");
    }

    // ==================== POST /campaigns/create (Scheduled) ====================
    
    @Test
    @Order(3)
    @DisplayName("POST /campaigns/create - Future date should create SCHEDULED campaign")
    public void testCreateScheduledCampaign() throws Exception {
        LocalDateTime futureDate = LocalDateTime.now().plusDays(2);
        String formattedDate = futureDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));

        mockMvc.perform(post("/campaigns/create")
                .param("name", "Diwali Offer")
                .param("subject", "Happy Diwali! 🎉")
                .param("content", "Special Diwali discount inside!")
                .param("scheduledAt", formattedDate))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/campaigns"));

        // Verify in database
        Campaign saved = campaignRepository.findAll().stream()
                .filter(c -> c.getName().equals("Diwali Offer"))
                .findFirst()
                .orElse(null);

        assertThat(saved).isNotNull();
        assertThat(saved.getSubject()).isEqualTo("Happy Diwali! 🎉");
        assertThat(saved.getStatus()).isEqualTo("SCHEDULED");
        assertThat(saved.getScheduledAt()).isAfter(LocalDateTime.now());

        System.out.println("✅ PASSED: POST /campaigns/create creates SCHEDULED campaign in DB");
    }

    // ==================== POST /campaigns/create (Immediate) ====================
    
    @Test
    @Order(4)
    @DisplayName("POST /campaigns/create - Past date should create SENDING campaign")
    public void testCreateImmediateCampaign() throws Exception {
        LocalDateTime pastDate = LocalDateTime.now().minusHours(1);
        String formattedDate = pastDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));

        mockMvc.perform(post("/campaigns/create")
                .param("name", "Flash Sale")
                .param("subject", "Flash Sale Now!")
                .param("content", "50% off everything!")
                .param("scheduledAt", formattedDate))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/campaigns"));

        // Verify in database
        Campaign saved = campaignRepository.findAll().stream()
                .filter(c -> c.getName().equals("Flash Sale"))
                .findFirst()
                .orElse(null);

        assertThat(saved).isNotNull();
        assertThat(saved.getStatus()).isEqualTo("SENDING");

        System.out.println("✅ PASSED: POST /campaigns/create creates SENDING campaign for past date");
    }

    // ==================== POST /campaigns/create (No Schedule Date) ====================
    
    @Test
    @Order(5)
    @DisplayName("POST /campaigns/create - No date should create immediate campaign")
    public void testCreateCampaignWithoutScheduleDate() throws Exception {
        mockMvc.perform(post("/campaigns/create")
                .param("name", "No Date Campaign")
                .param("subject", "No Date Subject")
                .param("content", "No Date Content")
                .param("scheduledAt", ""))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/campaigns"));

        Campaign saved = campaignRepository.findAll().stream()
                .filter(c -> c.getName().equals("No Date Campaign"))
                .findFirst()
                .orElse(null);

        assertThat(saved).isNotNull();
        assertThat(saved.getStatus()).isEqualTo("SENDING");

        System.out.println("✅ PASSED: POST /campaigns/create without date creates SENDING campaign");
    }
}