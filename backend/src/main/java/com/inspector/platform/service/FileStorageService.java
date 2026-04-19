package com.inspector.platform.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
@Slf4j
public class FileStorageService {

    private final Path rootPath;

    public FileStorageService(@Value("${app.upload.dir:uploads}") String uploadDir) {
        this.rootPath = Paths.get(uploadDir);
        try {
            Files.createDirectories(rootPath);
        } catch (IOException e) {
            log.error("Could not create upload directory", e);
        }
    }

    public String storeFile(MultipartFile file) {
        return storeFile(file, "messages");
    }

    public String storeFile(MultipartFile file, String directory) {
        String originalName = file.getOriginalFilename() == null ? "upload.bin" : Paths.get(file.getOriginalFilename()).getFileName().toString();
        String sanitizedName = originalName.replaceAll("[^A-Za-z0-9._-]", "_");
        String fileName = UUID.randomUUID() + "_" + sanitizedName;
        try {
            Path directoryPath = rootPath.resolve(directory);
            Files.createDirectories(directoryPath);
            Path targetLocation = directoryPath.resolve(fileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            return fileName;
        } catch (IOException e) {
            throw new RuntimeException("Could not store file " + fileName, e);
        }
    }

    public Path getFilePath(String fileName) {
        return getFilePath("messages", fileName);
    }

    public Path getFilePath(String directory, String fileName) {
        return rootPath.resolve(directory).resolve(fileName);
    }

    public String getPublicUrl(String directory, String fileName) {
        return "/uploads/" + directory + "/" + fileName;
    }
}
