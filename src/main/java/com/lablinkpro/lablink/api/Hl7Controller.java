package com.lablinkpro.lablink.api;

import com.lablinkpro.lablink.application.Hl7QueryService;
import com.lablinkpro.lablink.infra.persistence.InboundMessageEntity;
import com.lablinkpro.lablink.protocol.hl7.model.MessageData;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;
import java.util.UUID;

@Tag(name = "HL7", description = "Endpoints to ingest and query HL7 messages")
@RestController
@RequestMapping("/api/v1")
public class Hl7Controller {

    private final Hl7QueryService queryService;

    public Hl7Controller(Hl7QueryService queryService) {
        this.queryService = queryService;
    }

    @Operation(summary = "List latest inbound messages",
            description = "Returns the latest inbound raw payloads stored by the system.")
    @GetMapping("/messages/latest")
    public List<InboundMessageEntity> latest(@RequestParam(defaultValue = "50") int limit) {
        return queryService.latestInbound(limit);
    }

    @Operation(summary = "Get inbound message by id")
    @GetMapping("/messages/{id}")
    public InboundMessageEntity inbound(@PathVariable UUID id) {
        return queryService.inboundById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Inbound message not found"));
    }

    @Operation(summary = "Get parsed HL7 message data by HL7 message id")
    @GetMapping("/hl7/messages/{hl7MessageId}")
    public MessageData hl7(@PathVariable UUID hl7MessageId) {
        return queryService.hl7MessageData(hl7MessageId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "HL7 message not found"));
    }

    @Operation(
            summary = "Get latest parsed HL7 data filtered by sampleId",
            description = "Returns only the matching OBR(s) and their OBX results from the most recent message for the given sampleId. "
                    + "sampleId is resolved using OBR-3 (primary) with fallback to OBR-2."
    )
    @GetMapping("/hl7/by-sample/{sampleId}")
    public MessageData bySample(@PathVariable String sampleId) {
        if (sampleId == null || sampleId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "sampleId must not be blank");
        }

        return queryService.latestBySampleId(sampleId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "SampleId not found"));
    }
}
