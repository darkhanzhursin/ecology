package kz.ecology.platform.agent.dto;

import jakarta.validation.constraints.NotNull;
import kz.ecology.platform.agent.core.ReportType;
import lombok.Data;

import java.util.UUID;

@Data
public class StartSessionRequest {
    @NotNull
    private ReportType reportType;

    private UUID organizationId;
}
