package com.apps.dku_capstone_1st.service.fileuploadservice.components;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Service
public class FileHashService {
    
    @Value("${file.upload-dir}")
    private String uploadDir;
    
    /**
     * 파일의 SHA-256 해시값을 계산하여 반환합니다.
     * 
     * @param fileName 해시값을 계산할 파일 이름
     * @return SHA-256 해시값을 16진수 문자열로 반환
     * @throws IOException 파일을 읽는 중 오류 발생 시
     * @throws NoSuchAlgorithmException SHA-256 알고리즘을 사용할 수 없는 경우
     */
    public String calculateSHA256Hash(String fileName) throws IOException, NoSuchAlgorithmException {
        Path filePath = Paths.get(uploadDir, fileName);
        
        if (!Files.exists(filePath)) {
            throw new IOException("File not found: " + filePath);
        }
        
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        
        try (InputStream is = Files.newInputStream(filePath)) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = is.read(buffer)) > 0) {
                digest.update(buffer, 0, read);
            }
        }
        
        byte[] hashBytes = digest.digest();
        
        // 16진수 문자열로 변환
        StringBuilder hexString = new StringBuilder();
        for (byte hashByte : hashBytes) {
            String hex = Integer.toHexString(0xff & hashByte);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        
        return hexString.toString();
    }
}