package com.apps.dku_capstone_1st.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.apps.dku_capstone_1st.controller.VirusTotalController;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

@Service
public class FileUploadService {

    @Value("${file.upload-dir}")
    private String uploadDir;
    private Path fileStoragePath;

    public FileUploadService(VirusTotalController virusTotalController,
            FinalReportService finalReportService, FileHashService fileHashService) {
    }

    @PostConstruct
    public void init() {
        try {
            fileStoragePath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(fileStoragePath);
        } catch (IOException e) {
            throw new RuntimeException("Could not create upload directory", e);
        }
    }

    public String storeFile(MultipartFile file) throws NoSuchAlgorithmException {
        try {
            // 파일 확장자 체크
            /*
             * if (!file.getOriginalFilename().endsWith(".apk")) {
             * throw new RuntimeException("Only APK files are allowed");
             * }
             */

            // 파일명 충돌 방지를 위해 고유 이름 생성
            String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();

            // 파일 저장
            Path targetLocation = fileStoragePath.resolve(fileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            // System.out.println("hashtest -> " +
            // fileHashService.calculateSHA256Hash(fileName));

            /*
             * //파일 해시 디버깅용
             * String hashValue = fileHashService.calculateSHA256Hash(fileName);
             * System.out.println("hashValue -> " + hashValue);
             */

            // 파일 저장 이름 반환
            return fileName;
        } catch (IOException ex) {
            throw new RuntimeException("Could not store file", ex);
        }
    }
}