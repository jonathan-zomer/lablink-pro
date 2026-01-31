package com.lablinkpro.lablink.infra.persistence;

import jakarta.persistence.*;
import lombok.Getter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Entity
@Table(name = "inbound_messages")
public class InboundMessageEntity {

    @Id
    private UUID id;

    @Column(name = "received_at", nullable = false)
    private OffsetDateTime receivedAt;

    @Column(name = "protocol", nullable = false)
    private String protocol;

    @Column(name = "parse_status", nullable = false)
    private String parseStatus;

    @Column(name = "source_id")
    private String sourceId;

    @Lob
    @Column(name = "raw_payload", nullable = false)
    private String rawPayload;

    @Lob
    @Column(name = "decoded_payload", nullable = false)
    private String decodedPayload;

    @Lob
    @Column(name = "error_details")
    private String errorDetails;

    public InboundMessageEntity() {
    }

    public static InboundMessageEntity createNew(String protocol, String sourceId, String rawPayload, String decodedPayload) {
        InboundMessageEntity e = new InboundMessageEntity();
        e.id = UUID.randomUUID();
        e.receivedAt = OffsetDateTime.now();
        e.protocol = protocol;
        e.sourceId = sourceId;
        e.rawPayload = rawPayload;
        e.decodedPayload = decodedPayload;
        e.parseStatus = "PARSED";
        return e;
    }

    public void markFailed(Exception ex) {
        this.parseStatus = "FAILED";
        this.errorDetails = ex == null ? null : ex.getMessage();
    }

}
