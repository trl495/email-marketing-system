package com.trl.ems.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.trl.ems.repository.SubscriberRepository;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class BulkUploadService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private SubscriberRepository subscriberRepository;

    public String processCsvUpload(MultipartFile file) {
        List<String[]> records = new ArrayList<>();
        Set<String> seenEmails = new HashSet<>();
        int insertedCount = 0;
        int skippedCount = 0;

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            String line;
            boolean isFirstLine = true;

            while ((line = reader.readLine()) != null) {
                // Skip header row
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }

                // CSV format: name,email (e.g., "John Doe,john@example.com")
                String[] fields = line.split(",");
                if (fields.length >= 2) {
                    String name = fields[0].trim();
                    String email = fields[1].trim();

                    // Skip if email already exists in DB
                    if (subscriberRepository.existsByEmail(email)) {
                        skippedCount++;
                        continue;
                    }

                    // Skip if same email appeared earlier in this file
                    if (!seenEmails.add(email)) {
                        skippedCount++;
                        continue;
                    }

                    records.add(new String[]{name, email});
                }
            }

            // Bulk insert
            if (!records.isEmpty()) {
                insertedCount = insertBatch(records);
            }

            return String.format(
                "✅ Upload Complete! Inserted: %d | Skipped (Duplicate): %d | Total: %d",
                insertedCount, skippedCount, records.size() + skippedCount
            );

        } catch (Exception e) {
            return "❌ Error processing file: " + e.getMessage();
        }
    }

    private int insertBatch(List<String[]> records) {
        String sql = "INSERT INTO subscribers (name, email, is_active, created_at) VALUES (?, ?, ?, ?)";
        Timestamp now = Timestamp.valueOf(LocalDateTime.now());

        // Returns int[][] - one array per batch of 1000
        int[][] results = jdbcTemplate.batchUpdate(sql, records, 1000,
            (PreparedStatement ps, String[] record) -> {
                ps.setString(1, record[0]);   // name
                ps.setString(2, record[1]);   // email
                ps.setBoolean(3, true);       // is_active
                ps.setTimestamp(4, now);      // created_at
            });

        int total = 0;
        for (int[] batch : results) {
            total += batch.length;
        }
        return total;
    }
}