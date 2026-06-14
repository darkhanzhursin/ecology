package kz.ecology.platform.rag.retriever;

import kz.ecology.platform.embedding.service.EmbeddingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class VectorRetriever {

    private final EmbeddingService embeddingService;
    private final EntityManager entityManager;

    @Value("${agent.max-rag-results:5}")
    private int maxResults;

    /**
     * Ищет наиболее релевантные chunks по cosine similarity.
     */
    public List<RetrievedChunk> retrieve(String query) {
        return retrieve(query, maxResults);
    }

    public List<RetrievedChunk> retrieve(String query, int topK) {
        float[] queryEmbedding = embeddingService.embed(query);
        String vectorStr = arrayToVectorString(queryEmbedding);

        Query nativeQuery = entityManager.createNativeQuery(
                """
                SELECT dc.content, rd.title,
                       1 - (dc.embedding <=> :embedding::vector) AS similarity
                FROM document_chunks dc
                JOIN regulatory_documents rd ON rd.id = dc.document_id
                WHERE dc.embedding IS NOT NULL
                ORDER BY dc.embedding <=> :embedding::vector
                LIMIT :limit
                """
        );
        nativeQuery.setParameter("embedding", vectorStr);
        nativeQuery.setParameter("limit", topK);

        List<Object[]> results = nativeQuery.getResultList();
        List<RetrievedChunk> chunks = new ArrayList<>();

        for (Object[] row : results) {
            chunks.add(RetrievedChunk.builder()
                    .content((String) row[0])
                    .documentTitle((String) row[1])
                    .similarity(((Number) row[2]).doubleValue())
                    .build());
        }

        log.debug("Retrieved {} chunks for query: '{}'", chunks.size(), query.substring(0, Math.min(50, query.length())));
        return chunks;
    }

    private String arrayToVectorString(float[] embedding) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < embedding.length; i++) {
            if (i > 0) sb.append(",");
            sb.append(embedding[i]);
        }
        sb.append("]");
        return sb.toString();
    }

    @lombok.Builder
    @lombok.Data
    @lombok.AllArgsConstructor
    public static class RetrievedChunk {
        private String content;
        private String documentTitle;
        private double similarity;
    }
}
