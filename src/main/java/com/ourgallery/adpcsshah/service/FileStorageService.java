package com.ourgallery.adpcsshah.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileStorageService {
    private final Path uploadDirectory;

    public FileStorageService(@Value("${app.upload-dir:uploads}") String uploadDirectory) {
        this.uploadDirectory = Paths.get(uploadDirectory).toAbsolutePath().normalize();
    }

    public StoredFile store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("A non-empty video file is required");
        }

        String originalName = Paths.get(file.getOriginalFilename() == null
                        ? "video"
                        : file.getOriginalFilename())
                .getFileName()
                .toString();
        String storedName = UUID.randomUUID() + "-" + originalName;

        try {
            Files.createDirectories(uploadDirectory);
            Files.copy(file.getInputStream(), uploadDirectory.resolve(storedName));
            return new StoredFile(originalName, storedName, file.getContentType(), file.getSize());
        } catch (IOException exception) {
            throw new IllegalStateException("Could not store video file", exception);
        }
    }

    public Resource load(String storedName) {
        try {
            Path file = uploadDirectory.resolve(storedName).normalize();
            if (!file.startsWith(uploadDirectory)) {
                throw new IllegalArgumentException("Invalid video file path");
            }
            Resource resource = new UrlResource(file.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new IllegalArgumentException("Video file is unavailable");
            }
            return resource;
        } catch (IOException exception) {
            throw new IllegalArgumentException("Video file is unavailable", exception);
        }
    }

    public record StoredFile(String originalName, String storedName, String contentType, long size) {
    }
}