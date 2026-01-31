package com.lablinkpro.lablink.infra.persistence;

import jakarta.persistence.*;
import lombok.Getter;

import java.util.UUID;

@Getter
@Entity
@Table(name = "hl7_messages")
public class Hl7MessageEntity {

    @Id
    private UUID id;

    @Column(name = "inbound_message_id", nullable = false)
    private UUID inboundMessageId;

    @Lob
    @Column(name = "decoded_hl7", nullable = false)
    private String decodedHl7;

    public Hl7MessageEntity() {}

    public static Hl7MessageEntity createNew(UUID inboundMessageId, String decodedHl7) {
        Hl7MessageEntity e = new Hl7MessageEntity();
        e.id = UUID.randomUUID();
        e.inboundMessageId = inboundMessageId;
        e.decodedHl7 = decodedHl7;
        return e;
    }

}
