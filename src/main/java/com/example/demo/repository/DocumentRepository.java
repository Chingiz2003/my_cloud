package com.example.demo.repository;

import com.example.demo.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, Long> {
    long countByProjectId(Long projectId);
    List<Document> findByProjectId(Long projectId);
    List<Document> findByProjectIdAndUploadedAtBetween(Long projectId, LocalDateTime from, LocalDateTime to);
}
