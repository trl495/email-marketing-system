package com.trl.ems.controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.trl.ems.service.BulkUploadService;

@Controller
@RequestMapping("/subscribers")
public class BulkUploadController {

    @Autowired
    private BulkUploadService bulkUploadService;

    @PostMapping("/bulk-upload")
    public String uploadCsv(
            @RequestParam("file") MultipartFile file,
            RedirectAttributes redirectAttributes) {

        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "❌ Please select a CSV file!");
            return "redirect:/subscribers";
        }

        // Check if file is CSV
        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase().endsWith(".csv")) {
            redirectAttributes.addFlashAttribute("error", "❌ Please upload a .csv file only!");
            return "redirect:/subscribers";
        }

        String result = bulkUploadService.processCsvUpload(file);
        redirectAttributes.addFlashAttribute("success", result);

        return "redirect:/subscribers";
    }
}