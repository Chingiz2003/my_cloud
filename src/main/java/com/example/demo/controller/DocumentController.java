package com.example.demo.controller;

import com.example.demo.entity.Document;
import com.example.demo.exception.BusinessException;
import com.example.demo.exception.NotFoundException;
import com.example.demo.service.DocumentService;
import com.example.demo.service.ProjectService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/documents")
public class DocumentController {

    private final DocumentService documentService;
    private final ProjectService projectService;

    public DocumentController(DocumentService documentService,
            ProjectService projectService) {
        this.documentService = documentService;
        this.projectService = projectService;
    }

    @GetMapping
    public String list(Model model, @RequestParam(name = "q", required = false) String q) {
        var all = documentService.findAll();
        if (q != null && !q.isBlank()) {
            var qq = q.trim().toLowerCase();
            all = all.stream()
                    .filter(d -> d.getFileName() != null && d.getFileName().toLowerCase().contains(qq))
                    .toList();
            model.addAttribute("query", q);
        } else {
            model.addAttribute("query", "");
        }
        model.addAttribute("documents", all);
        return "documents/list";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        if (!model.containsAttribute("document")) {
            model.addAttribute("document", new Document());
        }
        model.addAttribute("mode", "create");
        model.addAttribute("projects", projectService.findAll());
        return "documents/form";
    }

    @PostMapping
    public String create(@ModelAttribute("document") Document document,
            @RequestParam("projectId") Long projectId,
            @RequestParam(name = "file", required = false) MultipartFile file,
            Model model) {
        try {
            documentService.create(document, projectId, file);
            return "redirect:/documents";
        } catch (BusinessException | NotFoundException ex) {
            model.addAttribute("mode", "create");
            model.addAttribute("projects", projectService.findAll());
            model.addAttribute("error", ex.getMessage());
            return "documents/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") Long id, Model model) {
        try {
            model.addAttribute("document", documentService.getById(id));
            model.addAttribute("mode", "edit");
            model.addAttribute("projects", projectService.findAll());
            return "documents/form";
        } catch (NotFoundException ex) {
            model.addAttribute("error", ex.getMessage());
            return "documents/list";
        }
    }

    @PostMapping("/{id}")
    public String update(@PathVariable("id") Long id,
            @ModelAttribute("document") Document document,
            @RequestParam("projectId") Long projectId,
            @RequestParam(name = "file", required = false) MultipartFile newFile,
            Model model) {
        try {
            documentService.update(id, document, projectId, newFile);
            return "redirect:/documents";
        } catch (BusinessException | NotFoundException ex) {
            model.addAttribute("mode", "edit");
            model.addAttribute("projects", projectService.findAll());
            model.addAttribute("error", ex.getMessage());
            return "documents/form";
        }
    }

    // Скачать файл
    // Скачать файл
    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable("id") Long id) {
        Document doc = documentService.getById(id);
        Resource res = documentService.loadAsResource(id);
        String fileName = (doc.getFileName() != null && !doc.getFileName().isBlank()) ? doc.getFileName() : "file";
        String contentType = (doc.getFileType() != null && !doc.getFileType().isBlank())
                ? doc.getFileType()
                : MediaType.APPLICATION_OCTET_STREAM_VALUE;

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentType(MediaType.parseMediaType(contentType))
                .body(res);
    }

    // Просмотр inline
    @GetMapping("/{id}/inline")
    public ResponseEntity<Resource> inline(@PathVariable("id") Long id) {
        Document doc = documentService.getById(id);
        Resource res = documentService.loadAsResource(id);
        String fileName = (doc.getFileName() != null && !doc.getFileName().isBlank()) ? doc.getFileName() : "file";
        String contentType = (doc.getFileType() != null && !doc.getFileType().isBlank())
                ? doc.getFileType()
                : MediaType.APPLICATION_OCTET_STREAM_VALUE;

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
                .contentType(MediaType.parseMediaType(contentType))
                .body(res);
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") Long id) {
        documentService.delete(id);
        return "redirect:/documents";
    }
}
