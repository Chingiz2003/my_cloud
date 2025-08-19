package com.example.demo.storage;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Path;

public interface FileStorage {
    void init();
    String store(MultipartFile file, String suggestedName); // возвращает сохранённое имя
    Resource loadAsResource(String storedFileName);
    Path load(String storedFileName);
    boolean delete(String storedFileName);
}
