package com.lablinkpro.lablink.infra.persistence;

import jakarta.persistence.*;
import lombok.Getter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Entity
@Table(name = "hl7_sample_index", indexes = {
        @Index(name = "idx_hl7_sample", columnList = "sample_id,received_at")
})
public class Hl7SampleIndexEntity {

    @Id
    private UUID id;

    @Column(name = "sample_id", nullable = false)
    private String sampleId;

    @Column(name = "hl7_message_id", nullable = false)
    private UUID hl7MessageId;

    @Column(name = "received_at", nullable = false)
    private OffsetDateTime receivedAt;

    public Hl7SampleIndexEntity() {}

    public static Hl7SampleIndexEntity createNew(String sampleId, UUID hl7MessageId, OffsetDateTime receivedAt) {
        Hl7SampleIndexEntity e = new Hl7SampleIndexEntity();
        e.id = UUID.randomUUID();
        e.sampleId = sampleId;
        e.hl7MessageId = hl7MessageId;
        e.receivedAt = receivedAt;
        return e;
    }

}
