package com.example.demo.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Component
public class FileSystemStorage implements FileStorage {

    private final Path root;

    public FileSystemStorage(@Value("${app.upload-dir}") String uploadDir) {
        this.root = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @PostConstruct
    @Override
    public void init() {
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new RuntimeException("Не удалось создать каталог загрузок: " + root, e);
        }
    }

    @Override
    public String store(MultipartFile file, String suggestedName) {
        if (file == null || file.isEmpty()) throw new RuntimeException("Файл не передан");
        String original = StringUtils.cleanPath(file.getOriginalFilename() == null ? "" : file.getOriginalFilename());
        String ext = "";
        int dot = original.lastIndexOf('.');
        if (dot >= 0) ext = original.substring(dot);
        String base = (suggestedName != null && !suggestedName.isBlank()) ? suggestedName : UUID.randomUUID().toString();
        String stored = base + ext;

        try {
            Path target = root.resolve(stored).normalize();
            // если имя занято — добавим UUID хвост
            if (Files.exists(target)) {
                stored = base + "-" + UUID.randomUUID() + ext;
                target = root.resolve(stored).normalize();
            }
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return stored;
        } catch (IOException e) {
            throw new RuntimeException("Ошибка сохранения файла", e);
        }
    }

    @Override
    public Resource loadAsResource(String storedFileName) {
        return new FileSystemResource(load(storedFileName));
    }

    @Override
    public Path load(String storedFileName) {
        return root.resolve(storedFileName).normalize();
    }

    @Override
    public boolean delete(String storedFileName) {
        if (storedFileName == null || storedFileName.isBlank()) return true;
        try {
            return Files.deleteIfExists(load(storedFileName));
        } catch (IOException e) {
            return false;
        }
    }
}
