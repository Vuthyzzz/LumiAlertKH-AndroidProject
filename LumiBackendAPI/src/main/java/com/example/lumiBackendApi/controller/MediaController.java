package com.example.lumiBackendApi.controller;

import com.example.lumiBackendApi.dto.ImageUploadResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@RestController
public class MediaController {
    private static final long MAX_IMAGE_BYTES = 10L * 1024 * 1024;
    private final Path mediaDirectory;

    public MediaController(@Value("${app.media-dir:uploads}") String mediaDirectory) {
        this.mediaDirectory = Path.of(mediaDirectory).toAbsolutePath().normalize();
    }

    @PostMapping(value = "/api/media/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ImageUploadResponse> uploadImage(@RequestPart("file") MultipartFile file) {
        if (file.isEmpty() || file.getSize() > MAX_IMAGE_BYTES) {
            throw new IllegalArgumentException("Image must be non-empty and no larger than 10 MB");
        }

        String extension = switch (String.valueOf(file.getContentType()).toLowerCase(Locale.ROOT)) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> throw new IllegalArgumentException("Only JPEG, PNG, and WebP images are supported");
        };

        String fileName = UUID.randomUUID() + extension;
        try {
            Files.createDirectories(mediaDirectory);
            try (var inputStream = file.getInputStream()) {
                Files.copy(inputStream, mediaDirectory.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Could not save uploaded image", exception);
        }
        return ResponseEntity.ok(new ImageUploadResponse("/media/images/" + fileName));
    }

    @GetMapping("/media/images/{fileName}")
    public ResponseEntity<Resource> getImage(@PathVariable String fileName) {
        if (!fileName.matches("[a-fA-F0-9-]{36}\\.(jpg|png|webp)")) {
            return ResponseEntity.notFound().build();
        }
        Path imagePath = mediaDirectory.resolve(fileName).normalize();
        if (!imagePath.getParent().equals(mediaDirectory) || !Files.isRegularFile(imagePath)) {
            return ResponseEntity.notFound().build();
        }
        MediaType contentType = fileName.endsWith(".png") ? MediaType.IMAGE_PNG
                : fileName.endsWith(".webp") ? MediaType.parseMediaType("image/webp") : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok()
                .contentType(contentType)
                .cacheControl(CacheControl.maxAge(30, TimeUnit.DAYS).cachePublic())
                .body(new FileSystemResource(imagePath));
    }
}

