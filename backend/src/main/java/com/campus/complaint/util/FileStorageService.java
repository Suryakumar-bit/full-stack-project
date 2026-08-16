package com.campus.complaint.util;

import com.campus.complaint.entity.ComplaintImage;
import com.campus.complaint.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Persists complaint image files under <uploadDir>/<complaintNo>/ and
 * returns entity metadata for database storage.
 */
@Service
public class FileStorageService {

    private final Path uploadPath;
    private final Set<String> allowedTypes;

    public FileStorageService(@Value("${app.upload.dir}") String uploadDir,
                              @Value("${app.upload.allowed-types}") String allowedTypes) {
        this.uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.allowedTypes = Arrays.stream(allowedTypes.split(","))
                .map(String::trim)
                .collect(Collectors.toSet());
    }

    public List<ComplaintImage> store(List<MultipartFile> files, String subDir) {
        List<ComplaintImage> images = new ArrayList<>();
        if (files == null) {
            return images;
        }
        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) {
                continue;
            }
            validate(file);
            try {
                Path dir = uploadPath.resolve(subDir).normalize();
                Files.createDirectories(dir);

                String original = StringUtils.cleanPath(
                        file.getOriginalFilename() == null ? "image" : file.getOriginalFilename());
                String storedName = UUID.randomUUID().toString().replace("-", "")
                        + "-" + original.replaceAll("[^a-zA-Z0-9._-]", "_");

                Path target = dir.resolve(storedName).normalize();
                if (!target.startsWith(uploadPath)) {
                    throw new BadRequestException("Invalid file path");
                }
                Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

                images.add(ComplaintImage.builder()
                        .fileName(original)
                        .filePath(subDir + "/" + storedName)
                        .contentType(file.getContentType())
                        .fileSize(file.getSize())
                        .build());
            } catch (IOException ex) {
                throw new BadRequestException("Could not store file: " + file.getOriginalFilename());
            }
        }
        return images;
    }

    private void validate(MultipartFile file) {
        String type = file.getContentType();
        if (type == null || !allowedTypes.contains(type.toLowerCase())) {
            throw new BadRequestException("Only JPG, PNG or WEBP images are allowed");
        }
    }
}
