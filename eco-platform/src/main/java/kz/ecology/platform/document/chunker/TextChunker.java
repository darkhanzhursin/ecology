package kz.ecology.platform.document.chunker;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class TextChunker {

    @Value("${document.chunk.size:1000}")
    private int chunkSize;

    @Value("${document.chunk.overlap:200}")
    private int overlap;

    /**
     * Разбивает текст на chunks с перекрытием.
     * Старается разбивать по границам абзацев/предложений.
     */
    public List<String> chunk(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }

        List<String> chunks = new ArrayList<>();
        String[] paragraphs = text.split("\\n\\s*\\n");
        StringBuilder current = new StringBuilder();

        for (String paragraph : paragraphs) {
            String trimmed = paragraph.trim();
            if (trimmed.isEmpty()) continue;

            if (current.length() + trimmed.length() > chunkSize && !current.isEmpty()) {
                chunks.add(current.toString().trim());

                // Overlap: keep the tail of the current chunk
                String currentText = current.toString();
                int overlapStart = Math.max(0, currentText.length() - overlap);
                current = new StringBuilder(currentText.substring(overlapStart));
            }

            if (!current.isEmpty()) {
                current.append("\n\n");
            }
            current.append(trimmed);
        }

        if (!current.isEmpty()) {
            chunks.add(current.toString().trim());
        }

        return chunks;
    }
}
