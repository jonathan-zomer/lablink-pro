package com.lablinkpro.lablink.protocol.hl7.model;

import com.lablinkpro.lablink.protocol.hl7.parser.MessageDataParser;
import com.lablinkpro.lablink.protocol.llp.LLP;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MessageDataFilterTest {

    @Test
    void shouldFilterBySampleIdReturningOnlyMatchingObr() {

        // 1 PID com 2 OBRs (cada um com 1 OBX), para validar que o filtro retorna só o OBR certo
        String hl7 =
                "MSH|^~\\&|APP|FAC|LIS|LAB|202401011200||ORU^R01|1|P|2.3.1"
                        + LLP.CR +
                        "PID|1||12345||SILVA^JOAO"
                        + LLP.CR +
                        "OBR|1||SAMPLE_A"
                        + LLP.CR +
                        "OBX|1|NM|GLU||90|mg/dL"
                        + LLP.CR +
                        "OBR|2||SAMPLE_B"
                        + LLP.CR +
                        "OBX|1|NM|GLU||110|mg/dL"
                        + LLP.CR;

        Message message = Message.fromDecoded(hl7);
        MessageDataParser parser = new MessageDataParser();
        MessageData data = parser.decode(message);

        MessageData filtered = data.filterBySampleId("SAMPLE_B");

        // Deve retornar 1 paciente (o mesmo PID), mas com apenas 1 order (o OBR da sample filtrada)
        assertEquals(1, filtered.getPatients().size(), "Deve manter apenas o PID que contém a amostra");
        assertEquals(1, filtered.getPatients().get(0).getObservations().size(), "Deve manter somente o OBR da sampleId filtrada");

        OBRSegment obr = filtered.getPatients().get(0).getObservations().get(0).getObr();

        // Valida sampleId usando OBR-3 (Filler), com fallback em OBR-2 (Placer) se necessário.
        String obr3 = obr.getField(OBRSegment.Fields.FILLER_ORDER_NUMBER);
        String obr2 = obr.getField(OBRSegment.Fields.PLACER_ORDER_NUMBER);
        String effectiveSampleId = (obr3 != null && !obr3.isBlank()) ? obr3 : obr2;

        assertEquals("SAMPLE_B", effectiveSampleId, "O OBR retornado deve ser exatamente o da sampleId solicitada");

        // E deve manter os OBX daquele OBR
        assertEquals(1, filtered.getPatients().get(0).getObservations().get(0).getResults().size(), "Deve manter os OBX do OBR filtrado");
        OBXSegment obx = filtered.getPatients().get(0).getObservations().get(0).getResults().get(0);
        assertEquals("110", obx.getField(OBXSegment.Fields.OBSERVATION_VALUE));
    }

    @Test
    void shouldReturnEmptyWhenSampleIdNotFound() {

        String hl7 =
                "MSH|^~\\&|APP|FAC|LIS|LAB|202401011200||ORU^R01|1|P|2.3.1"
                        + LLP.CR +
                        "PID|1||12345||SILVA^JOAO"
                        + LLP.CR +
                        "OBR|1||SAMPLE_A"
                        + LLP.CR +
                        "OBX|1|NM|GLU||90|mg/dL"
                        + LLP.CR;

        Message message = Message.fromDecoded(hl7);
        MessageDataParser parser = new MessageDataParser();
        MessageData data = parser.decode(message);

        MessageData filtered = data.filterBySampleId("SAMPLE_X");

        // Como não achou sampleId, deve vir sem pacientes (ou pacientes sem orders — mas o design atual remove os vazios)
        assertTrue(filtered.getPatients().isEmpty(), "Quando não encontra sampleId, deve retornar vazio (sem pacientes)");
    }

    @Test
    void shouldFilterBySampleIdUsingObr2WhenObr3IsEmpty() {

        // OBR-2 preenchido e OBR-3 vazio -> sampleId deve ser OBR-2
        String hl7 =
                "MSH|^~\\&|APP|FAC|LIS|LAB|202401011200||ORU^R01|1|P|2.3.1"
                        + LLP.CR +
                        "PID|1||12345||SILVA^JOAO"
                        + LLP.CR +
                        // OBR|1|OBR-2|OBR-3
                        "OBR|1|PLACER_ABC||TEST^SERVICE"
                        + LLP.CR +
                        "OBX|1|NM|GLU||90|mg/dL"
                        + LLP.CR;

        Message message = Message.fromDecoded(hl7);
        MessageDataParser parser = new MessageDataParser();
        MessageData data = parser.decode(message);

        MessageData filtered = data.filterBySampleId("PLACER_ABC");

        assertEquals(1, filtered.getPatients().size(), "Deve manter o PID que contém a amostra");
        assertEquals(1, filtered.getPatients().get(0).getObservations().size(), "Deve manter o OBR cuja amostra bate");

        OBRSegment obr = filtered.getPatients().get(0).getObservations().get(0).getObr();

        String obr3 = obr.getField(OBRSegment.Fields.FILLER_ORDER_NUMBER); // OBR-3
        String obr2 = obr.getField(OBRSegment.Fields.PLACER_ORDER_NUMBER); // OBR-2
        String effectiveSampleId = (obr3 != null && !obr3.isBlank()) ? obr3 : obr2;

        assertEquals("PLACER_ABC", effectiveSampleId, "Deve usar OBR-2 quando OBR-3 estiver vazio");
    }

    @Test
    void shouldKeepAllObxUnderSameObr() {

        String hl7 =
                "MSH|^~\\&|BC-5380|Mindray|||20250313100134||ORU^R01|18|P|2.3.1"
                        + LLP.CR +
                        "PID|1||123||PACIENTE_TESTE"
                        + LLP.CR +
                        "OBR|1||SAMPLE999|00001^Automated Count^99MRC|||20250313100044"
                        + LLP.CR +
                        // vários OBX no mesmo OBR
                        "OBX|1|IS|08001^Take Mode^99MRC||A||||||F"
                        + LLP.CR +
                        "OBX|2|IS|08002^Blood Mode^99MRC||W||||||F"
                        + LLP.CR +
                        "OBX|3|NM|6690-2^WBC^LN||7.97|10*3/uL|4.00-10.00|N|||F"
                        + LLP.CR +
                        "OBX|4|NM|789-8^RBC^LN||4.56|10*6/uL|3.50-5.50|N|||F"
                        + LLP.CR +
                        "OBX|5|NM|718-7^HGB^LN||13.2|g/dL|11.0-16.0|N|||F"
                        + LLP.CR;

        Message message = Message.fromDecoded(hl7);
        MessageDataParser parser = new MessageDataParser();
        MessageData data = parser.decode(message);

        assertEquals(1, data.getPatients().size(), "Deve haver 1 PID");
        assertEquals(1, data.getPatients().get(0).getObservations().size(), "Deve haver 1 OBR");
        assertEquals(5, data.getPatients().get(0).getObservations().get(0).getResults().size(),
                "Deve manter todos os OBX dentro do mesmo OBR");

        // valida rapidamente que o último OBX também está presente
        OBXSegment last = data.getPatients().get(0).getObservations().get(0).getResults().get(4);
        assertEquals("13.2", last.getField(OBXSegment.Fields.OBSERVATION_VALUE));
    }

    @Test
    void shouldReturnAllObrsWhenMultipleObrHaveSameSampleId() {

        String hl7 =
                "MSH|^~\\&|APP|FAC|LIS|LAB|202401011200||ORU^R01|1|P|2.3.1"
                        + LLP.CR +
                        "PID|1||12345||SILVA^JOAO"
                        + LLP.CR +
                        // Dois OBRs com o mesmo OBR-3 (SAMPLE_B)
                        "OBR|1||SAMPLE_B|TEST1^Service"
                        + LLP.CR +
                        "OBX|1|NM|GLU||110|mg/dL"
                        + LLP.CR +
                        "OBR|2||SAMPLE_B|TEST2^Service"
                        + LLP.CR +
                        "OBX|1|NM|URE||35|mg/dL"
                        + LLP.CR;

        Message message = Message.fromDecoded(hl7);
        MessageDataParser parser = new MessageDataParser();
        MessageData data = parser.decode(message);

        MessageData filtered = data.filterBySampleId("SAMPLE_B");

        assertEquals(1, filtered.getPatients().size(), "Deve manter o PID que contém a amostra");
        assertEquals(2, filtered.getPatients().get(0).getObservations().size(),
                "Deve retornar todos os OBR que possuem a mesma sampleId");

        // valida cada OBR retornado bate com sampleId solicitado (OBR-3 prioritário)
        for (var order : filtered.getPatients().get(0).getObservations()) {
            OBRSegment obr = order.getObr();
            String obr3 = obr.getField(OBRSegment.Fields.FILLER_ORDER_NUMBER);
            String obr2 = obr.getField(OBRSegment.Fields.PLACER_ORDER_NUMBER);
            String effectiveSampleId = (obr3 != null && !obr3.isBlank()) ? obr3 : obr2;
            assertEquals("SAMPLE_B", effectiveSampleId);
        }
    }


}
