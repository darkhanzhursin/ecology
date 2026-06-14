package kz.ecology.platform.document.service;

import kz.ecology.platform.document.chunker.TextChunker;
import kz.ecology.platform.document.entity.DocumentChunk;
import kz.ecology.platform.document.entity.RegulatoryDocument;
import kz.ecology.platform.document.model.DocumentUploadRequest;
import kz.ecology.platform.document.parser.DocumentParser;
import kz.ecology.platform.embedding.service.EmbeddingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentService {

    private final DocumentParser parser;
    private final TextChunker chunker;
    private final EmbeddingService embeddingService;
    private final FileStorageService fileStorageService;
    private final EntityManager entityManager;

    @Transactional
    public RegulatoryDocument uploadAndProcess(MultipartFile file, DocumentUploadRequest request) {
        log.info("Processing document: {}", request.getTitle());

        // 1. Save file to MinIO
        String filePath = fileStorageService.store(file);

        // 2. Create regulatory document record
        RegulatoryDocument doc = RegulatoryDocument.builder()
                .title(request.getTitle())
                .documentType(request.getDocumentType())
                .documentNumber(request.getDocumentNumber())
                .adoptedDate(request.getAdoptedDate())
                .effectiveDate(request.getEffectiveDate())
                .sourceFilePath(filePath)
                .build();
        entityManager.persist(doc);

        // 3. Parse document text
        String text = parser.parse(file);

        // 4. Chunk text
        List<String> chunks = chunker.chunk(text);
        log.info("Document split into {} chunks", chunks.size());

        // 5. Create embeddings and save chunks
        for (int i = 0; i < chunks.size(); i++) {
            String chunkContent = chunks.get(i);
            float[] embedding = embeddingService.embed(chunkContent);

            DocumentChunk chunk = DocumentChunk.builder()
                    .document(doc)
                    .chunkIndex(i)
                    .content(chunkContent)
                    .metadata("{\"title\": \"" + request.getTitle() + "\", \"chunkIndex\": " + i + "}")
                    .build();
            entityManager.persist(chunk);

            // Store embedding via native query (pgvector)
            embeddingService.saveChunkEmbedding(chunk.getId(), embedding);
        }

        log.info("Document processed successfully: {} ({} chunks)", request.getTitle(), chunks.size());
        return doc;
    }

    public List<RegulatoryDocument> findAll() {
        return entityManager.createQuery(
                "SELECT d FROM RegulatoryDocument d ORDER BY d.createdAt DESC",
                RegulatoryDocument.class
        ).getResultList();
    }

    public RegulatoryDocument findById(UUID id) {
        return entityManager.find(RegulatoryDocument.class, id);
    }
}
