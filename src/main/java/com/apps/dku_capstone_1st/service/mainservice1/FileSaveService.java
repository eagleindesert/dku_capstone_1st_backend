package com.apps.dku_capstone_1st.service.mainservice1;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.apps.dku_capstone_1st.service.ReportSearchFromVTRepoService;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class FileSaveService {
    @Value("${file.upload-dir}")
    private String uploadDir;
    private Path fileStoragePath;

    public FileSaveService(
            ReportSearchFromVTRepoService finalReportService, FileHashService fileHashService) {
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

    public Map<String, String> storeFile(MultipartFile file) throws NoSuchAlgorithmException {
        try {
            // 파일 크기 체크 (30MB = 30 * 1024 * 1024 bytes)
            long maxFileSize = 30 * 1024 * 1024;
            if (file.getSize() > maxFileSize) {
                throw new IllegalArgumentException("파일 크기가 30MB를 초과합니다. 현재 파일 크기: " + (file.getSize() / 1024 / 1024) + "MB");
            }

            Map<String, String> response = new HashMap<>();

            // apk 파일인지 체크
            if (file.getOriginalFilename().endsWith(".apk")) {
                response.put("isApk", "true");
            }

            // 파일명 충돌 방지를 위해 고유 이름 생성
            String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
            response.put("fileName", fileName);

            // 파일 저장
            Path targetLocation = fileStoragePath.resolve(fileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            /*
             * //파일 해시 디버깅용
             * String hashValue = fileHashService.calculateSHA256Hash(fileName);
             * System.out.println("hashValue -> " + hashValue);
             */

            // 파일 저장 이름과 apk 여부를 반환
            return response;
        } catch (IOException ex) {
            throw new RuntimeException("Could not store file", ex);
        }
    }
}