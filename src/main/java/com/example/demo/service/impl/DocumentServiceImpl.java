package com.example.demo.service.impl;

import com.example.demo.entity.Document;
import com.example.demo.entity.Project;
import com.example.demo.exception.NotFoundException;
import com.example.demo.repository.DocumentRepository;
import com.example.demo.repository.ProjectRepository;
import com.example.demo.service.DocumentService;
import com.example.demo.storage.FileStorage;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class DocumentServiceImpl implements DocumentService {

    private final DocumentRepository documentRepository;
    private final ProjectRepository projectRepository;
    private final FileStorage storage;

    public DocumentServiceImpl(DocumentRepository documentRepository,
                               ProjectRepository projectRepository,
                               FileStorage storage) {
        this.documentRepository = documentRepository;
        this.projectRepository = projectRepository;
        this.storage = storage;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Document> findAll() {
        return documentRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Document getById(Long id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Документ не найден: id=" + id));
    }

    @Override
    public Document create(Document dto, Long projectId, MultipartFile file) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new NotFoundException("Проект не найден: id=" + projectId));

        Document d = new Document();
        d.setProject(project);

        // uploadedAt — LocalDateTime в вашей модели
        d.setUploadedAt(dto.getUploadedAt() != null ? dto.getUploadedAt() : LocalDateTime.now());

        if (file != null && !file.isEmpty()) {
            // сохраняем файл в файловом хранилище
            String stored = storage.store(file, null);
            // filePath — где лежит файл (имя/путь для хранения)
            d.setFilePath(stored);
            // fileName — исходное имя файла, удобное для отображения/скачивания
            d.setFileName(file.getOriginalFilename());
            // fileType — MIME
            d.setFileType(file.getContentType());
        } else {
            // без файла — используем то, что пришло в dto (если вы оставляете такой сценарий)
            d.setFileName(dto.getFileName());
            d.setFileType(dto.getFileType());
            d.setFilePath(dto.getFilePath());
        }

        return documentRepository.save(d);
    }

    @Override
    public Document update(Long id, Document dto, Long projectId, MultipartFile newFile) {
        Document d = getById(id);

        if (projectId != null) {
            Project project = projectRepository.findById(projectId)
                    .orElseThrow(() -> new NotFoundException("Проект не найден: id=" + projectId));
            d.setProject(project);
        }

        if (dto.getUploadedAt() != null) {
            d.setUploadedAt(dto.getUploadedAt()); // LocalDateTime
        }

        if (newFile != null && !newFile.isEmpty()) {
            // заменить файл: удалить старый, если был
            storage.delete(d.getFilePath());
            String stored = storage.store(newFile, null);
            d.setFilePath(stored);
            d.setFileName(newFile.getOriginalFilename());
            d.setFileType(newFile.getContentType());
        } else {
            // без новой загрузки — можно обновить метаданные
            if (dto.getFileName() != null && !dto.getFileName().isBlank()) {
                d.setFileName(dto.getFileName().trim());
            }
            d.setFileType(dto.getFileType());
            d.setFilePath(dto.getFilePath());
        }

        return documentRepository.save(d);
    }

    @Override
    public void delete(Long id) {
        Document d = getById(id);
        storage.delete(d.getFilePath());
        documentRepository.delete(d);
    }

    @Override
    @Transactional(readOnly = true)
    public Resource loadAsResource(Long id) {
        Document d = getById(id);
        if (d.getFilePath() == null || d.getFilePath().isBlank()) {
            throw new NotFoundException("У документа отсутствует прикреплённый файл");
        }
        return storage.loadAsResource(d.getFilePath());
    }
}
