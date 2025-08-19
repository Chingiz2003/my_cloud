package com.example.demo.service;

import com.example.demo.entity.Document;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface DocumentService {
    List<Document> findAll();
    Document getById(Long id);
    Document create(Document dto, Long projectId, MultipartFile file);               // файл опционален
    Document update(Long id, Document dto, Long projectId, MultipartFile newFile);  // замена файла опциональна
    void delete(Long id);
    Resource loadAsResource(Long id);
}
