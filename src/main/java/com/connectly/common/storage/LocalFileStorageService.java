package com.connectly.common.storage;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.connectly.common.exception.BadRequestException;

@Service
public class LocalFileStorageService implements FileStorageService {

    private final Path root;
    private final long maxSize;
    private final Set<String> allowedTypes;

    public LocalFileStorageService(
            @Value("${app.upload.dir:uploads}") String dir,
            @Value("${app.upload.max-size-bytes:5242880}") long maxSize,
            @Value("${app.upload.allowed-types:image/jpeg,image/png,image/webp}") String allowedTypes) {
        this.root = Path.of(dir).toAbsolutePath().normalize();
        this.maxSize = maxSize;
        this.allowedTypes = Set.of(allowedTypes.split(","));
        try { Files.createDirectories(this.root); } catch (IOException e) { throw new IllegalStateException("Cannot create upload dir", e); }
    }

    @Override
    public StoredFile store(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) throw new BadRequestException("File is required");
        if (file.getSize() > maxSize) throw new BadRequestException("File exceeds maximum allowed size");
        String contentType = file.getContentType();
        if (contentType == null || !allowedTypes.contains(contentType)) throw new BadRequestException("Unsupported file type");
        String cleanFolder = sanitizeFolder(folder);
        String ext = extensionFor(contentType);
        String filename = UUID.randomUUID() + ext;
        try {
            Path targetDir = root.resolve(cleanFolder).normalize();
            if (!targetDir.startsWith(root)) throw new BadRequestException("Invalid upload path");
            Files.createDirectories(targetDir);
            Path target = targetDir.resolve(filename).normalize();
            if (!target.startsWith(targetDir)) throw new BadRequestException("Invalid file name");
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
            String url = "/uploads/" + cleanFolder + "/" + filename;
            return new StoredFile(filename, url, contentType, file.getSize());
        } catch (IOException e) {
            throw new BadRequestException("Failed to store file");
        }
    }

    private String sanitizeFolder(String folder) {
        String clean = StringUtils.cleanPath(folder == null ? "misc" : folder).replace("\\", "/");
        if (clean.contains("..") || clean.startsWith("/") || clean.isBlank()) throw new BadRequestException("Invalid folder");
        return clean;
    }

    private String extensionFor(String contentType) {
        return switch (contentType) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> throw new BadRequestException("Unsupported file type");
        };
    }
}
