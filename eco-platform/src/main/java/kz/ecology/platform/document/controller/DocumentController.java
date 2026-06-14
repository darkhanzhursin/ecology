package kz.ecology.platform.document.controller;

import kz.ecology.platform.document.entity.RegulatoryDocument;
import kz.ecology.platform.document.model.DocumentUploadRequest;
import kz.ecology.platform.document.service.DocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<RegulatoryDocument> upload(
            @RequestPart("file") MultipartFile file,
            @RequestPart("metadata") DocumentUploadRequest request) {
        RegulatoryDocument doc = documentService.uploadAndProcess(file, request);
        return ResponseEntity.ok(doc);
    }

    @GetMapping
    public ResponseEntity<List<RegulatoryDocument>> list() {
        return ResponseEntity.ok(documentService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RegulatoryDocument> get(@PathVariable UUID id) {
        RegulatoryDocument doc = documentService.findById(id);
        if (doc == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(doc);
    }
}
