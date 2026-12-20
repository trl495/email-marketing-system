package com.trl.ems.controller;
import org.junit.jupiter.api.*;
import org.springframework.mock.web.MockMultipartFile;

import com.trl.ems.BaseTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("📥 BulkUploadController Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class BulkUploadControllerTest extends BaseTest {

    // ==================== POST /subscribers/bulk-upload (Valid CSV) ====================
    
    @Test
    @Order(1)
    @DisplayName("POST /subscribers/bulk-upload - Valid CSV should import subscribers")
    public void testBulkUploadValidCsv() throws Exception {
        String csvContent = "Name,Email\n" +
                "Arun Kumar,arun.bulk@test.com\n" +
                "Priya Sharma,priya.bulk@test.com\n" +
                "Raj Patel,raj.bulk@test.com\n";

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test-subscribers.csv",
                "text/csv",
                csvContent.getBytes()
        );

        mockMvc.perform(multipart("/subscribers/bulk-upload")
                .file(file))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/subscribers"))
                .andExpect(flash().attributeExists("success"));

        // Verify in database
        assertThat(subscriberRepository.findByEmail("arun.bulk@test.com")).isNotNull();
        assertThat(subscriberRepository.findByEmail("priya.bulk@test.com")).isNotNull();
        assertThat(subscriberRepository.findByEmail("raj.bulk@test.com")).isNotNull();

        System.out.println("✅ PASSED: POST /subscribers/bulk-upload imports CSV data to DB");
    }

    // ==================== POST /subscribers/bulk-upload (Empty File) ====================
    
    @Test
    @Order(2)
    @DisplayName("POST /subscribers/bulk-upload - Empty file should show error")
    public void testBulkUploadEmptyFile() throws Exception {
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file",
                "empty.csv",
                "text/csv",
                "".getBytes()
        );

        mockMvc.perform(multipart("/subscribers/bulk-upload")
                .file(emptyFile))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/subscribers"))
                .andExpect(flash().attributeExists("error"));

        System.out.println("✅ PASSED: POST /subscribers/bulk-upload with empty file shows error");
    }

    // ==================== POST /subscribers/bulk-upload (Wrong File Type) ====================
    
    @Test
    @Order(3)
    @DisplayName("POST /subscribers/bulk-upload - Non-CSV file should show error")
    public void testBulkUploadWrongFileType() throws Exception {
        MockMultipartFile txtFile = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "Some text content".getBytes()
        );

        mockMvc.perform(multipart("/subscribers/bulk-upload")
                .file(txtFile))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/subscribers"))
                .andExpect(flash().attributeExists("error"));

        System.out.println("✅ PASSED: POST /subscribers/bulk-upload with .txt file shows error");
    }

    // ==================== POST /subscribers/bulk-upload (Duplicate Emails) ====================
    
    @Test
    @Order(4)
    @DisplayName("POST /subscribers/bulk-upload - Duplicate emails should be skipped")
    public void testBulkUploadWithDuplicates() throws Exception {
        String csvContent = "Name,Email\n" +
                "John Duplicate,john@test.com\n" +  // Already exists
                "New User,newuser.bulk@test.com\n";

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "duplicates.csv",
                "text/csv",
                csvContent.getBytes()
        );

        long countBefore = subscriberRepository.count();

        mockMvc.perform(multipart("/subscribers/bulk-upload")
                .file(file))
                .andExpect(status().is3xxRedirection());

        // Only 1 new subscriber should be added (duplicate skipped)
        long countAfter = subscriberRepository.count();
        assertThat(countAfter).isEqualTo(countBefore + 1);

        System.out.println("✅ PASSED: POST /subscribers/bulk-upload skips duplicate emails");
    }
}