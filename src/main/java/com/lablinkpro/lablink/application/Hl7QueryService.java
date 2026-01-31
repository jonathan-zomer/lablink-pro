package com.lablinkpro.lablink.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lablinkpro.lablink.infra.persistence.*;
import com.lablinkpro.lablink.protocol.hl7.model.Message;
import com.lablinkpro.lablink.protocol.hl7.model.MessageData;
import com.lablinkpro.lablink.protocol.hl7.parser.MessageDataParser;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class Hl7QueryService {

    private final InboundMessageRepository inboundRepo;
    private final Hl7MessageRepository hl7Repo;
    private final Hl7SampleIndexRepository indexRepo;

    public Hl7QueryService(InboundMessageRepository inboundRepo,
                           Hl7MessageRepository hl7Repo,
                           Hl7SampleIndexRepository indexRepo) {
        this.inboundRepo = inboundRepo;
        this.hl7Repo = hl7Repo;
        this.indexRepo = indexRepo;
    }

    public List<InboundMessageEntity> latestInbound(int limit) {
        int size = Math.max(1, Math.min(limit, 200));
        return inboundRepo.findAllByOrderByReceivedAtDesc(PageRequest.of(0, size)).getContent();
    }

    public Optional<InboundMessageEntity> inboundById(UUID id) {
        return inboundRepo.findById(id);
    }

    public Optional<MessageData> hl7MessageData(UUID hl7MessageId) {
        return hl7Repo.findById(hl7MessageId).map(e -> {
            try {
                String decodedHl7 = e.getDecodedHl7();
                Message message = Message.fromDecoded(decodedHl7);
                return new MessageDataParser().decode(message);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        });
    }

    public Optional<Hl7MessageEntity> hl7MessageEntity(UUID id) {
        return hl7Repo.findById(id);
    }

    public Optional<MessageData> latestBySampleId(String sampleId) {
        return indexRepo.findTopBySampleIdOrderByReceivedAtDesc(sampleId)
                .flatMap(idx -> hl7MessageData(idx.getHl7MessageId())
                        .map(md -> md.filterBySampleId(sampleId)));
    }
}
