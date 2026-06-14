package kz.ecology.platform.document.parser;

import lombok.extern.slf4j.Slf4j;
import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@Component
@Slf4j
public class DocumentParser {

    private final Tika tika = new Tika();

    /**
     * Извлекает текст из PDF, DOCX, DOC, RTF и других форматов.
     */
    public String parse(MultipartFile file) {
        try (InputStream is = file.getInputStream()) {
            String text = tika.parseToString(is);
            log.info("Parsed document '{}': {} characters", file.getOriginalFilename(), text.length());
            return text;
        } catch (IOException | TikaException e) {
            throw new RuntimeException("Failed to parse document: " + file.getOriginalFilename(), e);
        }
    }
}
