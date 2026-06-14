package kz.ecology.platform.document.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

@Data
public class DocumentUploadRequest {

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Document type is required")
    private String documentType;

    private String documentNumber;
    private LocalDate adoptedDate;
    private LocalDate effectiveDate;
}
