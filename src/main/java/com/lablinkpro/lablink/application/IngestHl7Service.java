package com.lablinkpro.lablink.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lablinkpro.lablink.infra.persistence.*;
import com.lablinkpro.lablink.protocol.hl7.model.Message;
import com.lablinkpro.lablink.protocol.hl7.model.MessageData;
import com.lablinkpro.lablink.protocol.hl7.parser.MessageDataParser;
import com.lablinkpro.lablink.protocol.llp.LLP;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

@Service
public class IngestHl7Service {

    private final InboundMessageRepository inboundRepo;
    private final Hl7MessageRepository hl7Repo;
    private final Hl7SampleIndexRepository indexRepo;
    private final MessageDataParser dataParser;

    public IngestHl7Service(InboundMessageRepository inboundRepo,
                            Hl7MessageRepository hl7Repo,
                            Hl7SampleIndexRepository indexRepo) {
        this.inboundRepo = inboundRepo;
        this.hl7Repo = hl7Repo;
        this.indexRepo = indexRepo;
        this.dataParser = new MessageDataParser();
    }

    @Transactional
    public IngestResult ingest(String rawPayload, String sourceId) {
        String decoded = decodePossiblyMllp(rawPayload);
        InboundMessageEntity inbound = InboundMessageEntity.createNew("HL7", sourceId, rawPayload, decoded);
        inboundRepo.save(inbound);

        try {
            Message message = Message.fromDecoded(decoded);
            MessageData data = dataParser.decode(message);

            Hl7MessageEntity hl7 = Hl7MessageEntity.createNew(inbound.getId(), decoded);
            hl7Repo.save(hl7);

            Set<String> sampleIds = extractSampleIds(data);
            for (String sampleId : sampleIds) {
                indexRepo.save(Hl7SampleIndexEntity.createNew(sampleId, hl7.getId(), inbound.getReceivedAt()));
            }

            return new IngestResult(inbound.getId(), hl7.getId(), new ArrayList<>(sampleIds));
        } catch (Exception ex) {
            inbound.markFailed(ex);
            inboundRepo.save(inbound);
            return new IngestResult(inbound.getId(), null, List.of());
        }
    }

    /**
     * If the payload is MLLP-framed (SB..EB+CR), extracts the HL7 content.
     * Otherwise, returns the input as-is.
     */
    static String decodePossiblyMllp(String raw) {
        if (raw == null) return "";
        String body = raw;

        int sb = body.indexOf(LLP.SB);
        int eb = body.lastIndexOf(LLP.EB);
        if (sb >= 0 && eb > sb) {
            body = body.substring(sb + 1, eb);
        }

        // Normalize HL7 segment separators: always CR between segments
        // 1) CRLF -> CR
        body = body.replace("\r\n", "\r");
        // 2) LF -> CR
        body = body.replace("\n", "\r");

        return body;
    }


    private static Set<String> extractSampleIds(MessageData data) {
        Set<String> out = new TreeSet<>();
        for (MessageData.PatientGroup p : data.getPatients()) {
            for (MessageData.ObservationGroup o : p.getObservations()) {
                if (o.getObr() == null) continue;
                String sid = o.getObr().getSampleId();
                if (sid != null && !sid.isBlank()) out.add(sid);
            }
        }
        return out;
    }

    public record IngestResult(java.util.UUID inboundMessageId, java.util.UUID hl7MessageId, List<String> sampleIds) {}
}
