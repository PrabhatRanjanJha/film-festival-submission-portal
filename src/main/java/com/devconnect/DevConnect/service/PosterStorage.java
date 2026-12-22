package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Component
public class PosterStorage {
    public record Stored(String file, String contentType) {}

    private final Path root;

    public PosterStorage(@Value("${app.upload-dir}") String dir) {
        this.root = Path.of(dir).toAbsolutePath().normalize();
    }

    public Stored save(MultipartFile upload) {
        try {
            byte[] b = upload.getBytes();
            // Check the file's real bytes; the client's name and content type can lie.
            boolean png = b.length > 8 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G';
            boolean jpg = b.length > 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF;
            if (!png && !jpg) throw ApiException.badRequest("Poster must be a PNG or JPEG image");
            String name = UUID.randomUUID() + (png ? ".png" : ".jpg");
            Files.createDirectories(root);
            Files.write(root.resolve(name), b);
            return new Stored(name, png ? "image/png" : "image/jpeg");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public Resource load(String file) {
        Resource resource = new FileSystemResource(root.resolve(file));
        if (!resource.exists()) throw ApiException.notFound("Poster");
        return resource;
    }
}