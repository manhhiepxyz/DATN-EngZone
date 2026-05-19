package com.manhhiepxyz.englishlearning.service.user;

import com.manhhiepxyz.englishlearning.config.AudioStorageProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class ImageStorageService {

    private final AudioStorageProperties audioProperties;

    @Value("${app.server.base-url:http://localhost:8980}")
    private String serverBaseUrl;

    private static final List<String> ALLOWED_MIME_TYPES = Arrays.asList(
            "image/jpeg", "image/png", "image/webp", "image/gif");

    public String uploadAvatar(MultipartFile file, Long userId) throws IOException {
        validateImageFile(file);

        Path uploadPath = Paths.get(audioProperties.getUploadDir()).toAbsolutePath().normalize();
        Path mediaRoot = uploadPath.getParent();
        if (mediaRoot == null) mediaRoot = uploadPath;

        Path avatarDir = mediaRoot.resolve("avatars");
        if (!Files.exists(avatarDir)) {
            Files.createDirectories(avatarDir);
        }

        String originalFilename = file.getOriginalFilename();
        String extension = getFileExtension(originalFilename);
        String safeFilename = "user_" + userId + "_" + UUID.randomUUID().toString() + "." + extension;

        Path targetPath = avatarDir.resolve(safeFilename);

        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
        }

        log.info("Avatar uploaded: {} (Size: {} bytes)", targetPath, file.getSize());
        
        // ✅ Return relative path instead of full URL
        return "/media/avatars/" + safeFilename;
    }

    private void validateImageFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Ảnh không được để trống");
        }
        if (file.getSize() > 5 * 1024 * 1024) { // 5MB limit
            throw new IllegalArgumentException("File ảnh quá lớn (Max 5MB)");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_MIME_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("Định dạng ảnh không hợp lệ. Chỉ chấp nhận JPG, PNG, WEBP, GIF.");
        }
    }

    private String getFileExtension(String filename) {
        if (filename == null || filename.lastIndexOf(".") == -1) return "jpg";
        return filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
    }
}
