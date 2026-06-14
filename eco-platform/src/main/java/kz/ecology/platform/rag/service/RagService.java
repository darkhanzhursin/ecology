package kz.ecology.platform.rag.service;

import kz.ecology.platform.rag.dto.RagResult;
import kz.ecology.platform.rag.generator.RagGenerator;
import kz.ecology.platform.rag.retriever.VectorRetriever;
import kz.ecology.platform.rag.retriever.VectorRetriever.RetrievedChunk;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RagService {

    private final VectorRetriever retriever;
    private final RagGenerator generator;

    /**
     * Полный RAG pipeline: retrieve → generate.
     */
    public RagResult query(String question) {
        return query(question, 5);
    }

    public RagResult query(String question, int topK) {
        log.info("RAG query: {}", question);

        // 1. Retrieve relevant chunks
        List<RetrievedChunk> chunks = retriever.retrieve(question, topK);

        if (chunks.isEmpty()) {
            return RagResult.builder()
                    .answer("К сожалению, в базе нормативных документов не найдено релевантной информации по вашему запросу. " +
                            "Пожалуйста, загрузите необходимые нормативные документы или переформулируйте вопрос.")
                    .sources(List.of())
                    .build();
        }

        // 2. Generate answer
        String answer = generator.generate(question, chunks);

        // 3. Build result with sources
        List<RagResult.Source> sources = chunks.stream()
                .map(c -> RagResult.Source.builder()
                        .documentTitle(c.getDocumentTitle())
                        .chunkContent(c.getContent().substring(0, Math.min(200, c.getContent().length())) + "...")
                        .similarity(c.getSimilarity())
                        .build())
                .toList();

        return RagResult.builder()
                .answer(answer)
                .sources(sources)
                .build();
    }
}
