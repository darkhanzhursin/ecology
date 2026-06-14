package kz.ecology.platform.embedding.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.ollama.OllamaEmbeddingModel;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmbeddingService {

    private final OllamaEmbeddingModel embeddingModel;
    private final EntityManager entityManager;

    /**
     * Генерирует embedding для текста через Ollama bge-m3.
     */
    public float[] embed(String text) {
        var response = embeddingModel.call(
                new org.springframework.ai.embedding.EmbeddingRequest(
                        java.util.List.of(text),
                        org.springframework.ai.ollama.api.OllamaOptions.builder()
                                .model("bge-m3")
                                .build()
                )
        );
        double[] doubles = response.getResult().getOutput();
        float[] floats = new float[doubles.length];
        for (int i = 0; i < doubles.length; i++) {
            floats[i] = (float) doubles[i];
        }
        return floats;
    }

    /**
     * Сохраняет embedding в pgvector через native query.
     */
    public void saveChunkEmbedding(UUID chunkId, float[] embedding) {
        String vectorStr = arrayToVectorString(embedding);
        Query query = entityManager.createNativeQuery(
                "UPDATE document_chunks SET embedding = :embedding::vector WHERE id = :id"
        );
        query.setParameter("embedding", vectorStr);
        query.setParameter("id", chunkId);
        query.executeUpdate();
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
}
