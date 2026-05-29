package com.repair.controller;

import com.repair.config.FileUploadConfig;
import com.repair.vo.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@RestController
@RequestMapping("/upload")
public class FileUploadController {

    @Autowired
    private FileUploadConfig fileUploadConfig;

    @PostMapping
    public ApiResponse<Map<String, String>> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ApiResponse.error(400, "File is empty");
            }

            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            // Check file type
            String[] allowedTypes = fileUploadConfig.getAllowedTypesArray();
            boolean allowed = false;
            for (String type : allowedTypes) {
                if (extension.toLowerCase().endsWith(type.trim())) {
                    allowed = true;
                    break;
                }
            }
            if (!allowed) {
                return ApiResponse.error(400, "File type not allowed");
            }

            // Create date-based directory
            String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
            Path uploadPath = Paths.get(fileUploadConfig.getPath(), dateDir);
            Files.createDirectories(uploadPath);

            // Generate unique filename
            String newFilename = UUID.randomUUID().toString() + extension;
            Path targetPath = uploadPath.resolve(newFilename);
            file.transferTo(targetPath.toFile());

            String fileUrl = "/files/" + dateDir + "/" + newFilename;
            Map<String, String> result = new HashMap<>();
            result.put("url", fileUrl);
            result.put("filename", originalFilename);
            result.put("size", String.valueOf(file.getSize()));

            log.info("File uploaded: {} -> {}", originalFilename, fileUrl);
            return ApiResponse.success(result);

        } catch (IOException e) {
            log.error("File upload failed", e);
            return ApiResponse.error(500, "File upload failed: " + e.getMessage());
        }
    }

    @PostMapping("/batch")
    public ApiResponse<List<Map<String, String>>> uploadFiles(@RequestParam("files") MultipartFile[] files) {
        List<Map<String, String>> results = new ArrayList<>();
        for (MultipartFile file : files) {
            ApiResponse<Map<String, String>> result = uploadFile(file);
            if (result.getCode() == 200 && result.getData() != null) {
                results.add(result.getData());
            }
        }
        return ApiResponse.success(results);
    }
}
