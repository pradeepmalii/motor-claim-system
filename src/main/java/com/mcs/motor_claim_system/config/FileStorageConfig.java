
package com.mcs.motor_claim_system.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class FileStorageConfig {

    @Value("${file.upload-dir}")
    private String uploadDir;

    public Path getUploadPath() throws IOException {
        Path path = Paths.get(uploadDir).toAbsolutePath().normalize();

        Files.createDirectories(path);

        return path;
    }
}
