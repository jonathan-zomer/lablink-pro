package com.lablinkpro.lablink.application;

import com.lablinkpro.lablink.infra.persistence.*;
import com.lablinkpro.lablink.protocol.hl7.model.Message;
import com.lablinkpro.lablink.protocol.hl7.parser.MessageDataParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class IngestHl7ServiceTest {

    private static final char SB = 0x0b; // VT
    private static final char EB = 0x1c; // FS
    private static final char CR = 0x0d; // \r

    @Autowired IngestHl7Service ingestHl7Service;
    @Autowired InboundMessageRepository inboundMessageRepository;
    @Autowired Hl7SampleIndexRepository hl7SampleIndexRepository;
    @Autowired Hl7MessageRepository hl7MessageRepository;

    @BeforeEach
    void cleanDb() {
        hl7SampleIndexRepository.deleteAll();
        inboundMessageRepository.deleteAll();
    }

    @Test
    void shouldIngestPlainHl7Payload() {
        String sampleId = "SAMPLE-001";
        String hl7 = minimalHl7(sampleId);

        ingestHl7Service.ingest(hl7, "test-source");

        assertThat(inboundMessageRepository.count()).isEqualTo(1);
        InboundMessageEntity saved = inboundMessageRepository.findAll().get(0);

        assertThat(saved.getRawPayload()).contains("MSH|^~\\&|");
        assertThat(saved.getDecodedPayload()).contains("OBR|");
        assertThat(saved.getDecodedPayload()).startsWith("MSH|^~\\&|");

        String extractedSampleId = new MessageDataParser()
                .decode(Message.fromDecoded(saved.getDecodedPayload()))
                .getPatients().getFirst()
                .getObservations().getFirst()
                .getObr()
                .getSampleId();

        assertThat(extractedSampleId).isEqualTo(sampleId);

        Hl7SampleIndexEntity idx =
                hl7SampleIndexRepository.findTopBySampleIdOrderByReceivedAtDesc(sampleId)
                        .orElseThrow();

        Hl7MessageEntity hl72 = hl7MessageRepository.findById(idx.getHl7MessageId())
                .orElseThrow();

        assertThat(hl72.getInboundMessageId()).isEqualTo(saved.getId());

        assertThat(hl72.getDecodedHl7()).contains("OBR|1|PLACER-001|" + sampleId);
    }

    @Test
    void shouldIngestMllpWrappedPayload() {
        String sampleId = "SAMPLE-MLLP";
        String hl7 = minimalHl7(sampleId);
        String mllp = wrapMllp(hl7);

        ingestHl7Service.ingest(mllp, "mllp-source");

        assertThat(inboundMessageRepository.count()).isEqualTo(1);

        InboundMessageEntity saved = inboundMessageRepository.findAll().get(0);
        assertThat(saved.getDecodedPayload()).startsWith("MSH|^~\\&|");
        assertThat(saved.getDecodedPayload()).contains("OBR|");
        assertThat(saved.getDecodedPayload()).doesNotContain(String.valueOf(SB));
        assertThat(saved.getDecodedPayload()).doesNotContain(String.valueOf(EB));
    }

    @Test
    void shouldIndexLatestMessageForSampleId() throws Exception {
        String sampleId = "SAMPLE-LATEST";

        String hl7_1 = minimalHl7(sampleId).replace("MSG00001", "MSG00001");
        String hl7_2 = minimalHl7(sampleId).replace("MSG00001", "MSG00002");

        ingestHl7Service.ingest(hl7_1, "src");
        Thread.sleep(20);
        ingestHl7Service.ingest(hl7_2, "src");

        assertThat(inboundMessageRepository.count()).isEqualTo(2);

        Hl7SampleIndexEntity idx =
                hl7SampleIndexRepository.findTopBySampleIdOrderByReceivedAtDesc(sampleId)
                        .orElseThrow();

        Hl7MessageEntity hl7 = hl7MessageRepository.findById(idx.getHl7MessageId())
                .orElseThrow();

        assertThat(hl7.getDecodedHl7()).contains("MSG00002");

    }

    @Test
    void shouldAcceptDifferentLineEndings() {
        String sampleId = "SAMPLE-EOL";
        String hl7 = minimalHl7(sampleId);

        String lf = hl7.replace("\r", "\n");
        String crlf = hl7.replace("\r", "\r\n");

        ingestHl7Service.ingest(lf, "lf");
        ingestHl7Service.ingest(crlf, "crlf");

        assertThat(inboundMessageRepository.count()).isEqualTo(2);

        for (InboundMessageEntity e : inboundMessageRepository.findAll()) {
            String decoded = e.getDecodedPayload();
            assertThat(decoded).startsWith("MSH|^~\\&|");
            assertThat(decoded).contains("\rPID|");
            assertThat(decoded).contains("\rOBR|");
            assertThat(decoded).doesNotContain("\n");
        }
    }

    private static String minimalHl7(String sampleId) {
        return ""
                + "MSH|^~\\&|LIS|LAB|LABLINK|LAB|202601290900||ORM^O01|MSG00001|P|2.3\r"
                + "PID|1||123456^^^HOSP^MR||SILVA^JOAO\r"
                + "OBR|1|PLACER-001|" + sampleId + "|GLU^Glucose^L\r";
    }

    private static String wrapMllp(String hl7) {
        return SB + hl7 + EB + String.valueOf(CR);
    }
}
