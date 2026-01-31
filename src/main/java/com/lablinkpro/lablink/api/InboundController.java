package com.lablinkpro.lablink.api;

import com.lablinkpro.lablink.application.IngestHl7Service;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Inbound", description = "Endpoints for ingesting raw HL7 payloads")
@RestController
@RequestMapping("/api/v1")
public class InboundController {

    private final IngestHl7Service ingestService;

    public InboundController(IngestHl7Service ingestService) {
        this.ingestService = ingestService;
    }

    @Operation(
            summary = "Ingest HL7 message (receive-only)",
            description = "Receives an HL7 v2.x message as text/plain. Supports CR, CRLF and LF line endings."
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(
                    mediaType =  MediaType.TEXT_PLAIN_VALUE,
                    examples = @ExampleObject(
                            name = "ORU_R01 Example",
                            value =
                                    "MSH|^~\\\\&|APP|FAC|LIS|LAB|202401011200||ORU^R01|1|P|2.3.1\\r" +
                                            "PID|1||12345||DOE^JOHN\\r" +
                                            "OBR|1||SAMPLE123\\r" +
                                            "OBX|1|NM|WBC||7.5|10^3/uL\\r"
                    )
            )
    )
    @PostMapping(value = "/inbound", consumes = MediaType.TEXT_PLAIN_VALUE)
    public IngestHl7Service.IngestResult ingest(@org.springframework.web.bind.annotation.RequestBody @NotBlank String payload,
                                                @RequestHeader(name = "X-Source-Id", required = false) String sourceId) {
        return ingestService.ingest(payload, sourceId);
    }
}
