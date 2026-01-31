package com.lablinkpro.lablink.protocol.hl7.model;

import com.lablinkpro.lablink.protocol.llp.LLP;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MessageParseTest {

    @Test
    void shouldParseBasicHl7Message() {

        String hl7 =
                "MSH|^~\\&|ZYBIO|EXC200|||20230918101521||ORU^R01|20|P|2.5||||0||UNICODE|||"
                        + LLP.CR +
                        "PID|1||||JOAO DA SILVA TESTE|||F|||||||||||||||||||||||||||||||"
                        + LLP.CR +
                        "OBR|1|0003251210||ZYBIO^EXC200|||20230918092317|||1^7|||||SERUM||||||||||||||||||||||||||||||||||"
                        + LLP.CR +
                        "OBX|0|NM|2^COL||147|mg/dL||N|||||||||||20230918092317"
                        + LLP.CR;

        Message message = Message.fromDecoded(hl7);

        assertEquals(4, message.getSegments().size(), "Deve conter 4 segmentos HL7");

        MSHSegment msh = new MSHSegment(message.getSegments().get(0));
        assertEquals("ORU^R01", msh.getField(MSHSegment.Fields.MESSAGE_TYPE));
        assertEquals("2.5", msh.getField(MSHSegment.Fields.VERSION_ID));

        PIDSegment pid = new PIDSegment(message.getSegments().get(1));
        assertEquals("JOAO DA SILVA TESTE", pid.getField(PIDSegment.Fields.PATIENT_NAME));

        OBRSegment obr = new OBRSegment(message.getSegments().get(2));
        assertEquals("0003251210", obr.getSampleId());

        OBXSegment obx = new OBXSegment(message.getSegments().get(3));
        assertEquals("NM", obx.getField(OBXSegment.Fields.VALUE_TYPE));
        assertEquals("147", obx.getField(OBXSegment.Fields.OBSERVATION_VALUE));
        assertEquals("mg/dL", obx.getField(OBXSegment.Fields.UNITS));
    }

    @Test
    void shouldHandleDifferentSegmentLineEndings() {

        String base =
                "MSH|^~\\&|APP|FAC|LIS|LAB|202401011200||ORU^R01|1|P|2.3.1" + "%SEP%" +
                        "PID|1||12345||SILVA^JOAO" + "%SEP%" +
                        "OBR|1||SAMPLE123" + "%SEP%" +
                        "OBX|1|NM|WBC||7.5|10^3/uL";

        String hl7WithCR = base.replace("%SEP%", String.valueOf(LLP.CR));
        String hl7WithCRLF = base.replace("%SEP%", "" + LLP.CR + LLP.LF);
        String hl7WithLF = base.replace("%SEP%", String.valueOf(LLP.LF));

        Message m1 = Message.fromDecoded(hl7WithCR);
        Message m2 = Message.fromDecoded(hl7WithCRLF);
        Message m3 = Message.fromDecoded(hl7WithLF);

        assertEquals(4, m1.getSegments().size(), "CR deve gerar 4 segmentos");
        assertEquals(4, m2.getSegments().size(), "CRLF deve gerar 4 segmentos");
        assertEquals(4, m3.getSegments().size(), "LF deve gerar 4 segmentos");

        // Garantia mínima de consistência (segmentos na ordem esperada)
        assertEquals("MSH", m1.getSegments().get(0).getSegmentName());
        assertEquals("PID", m1.getSegments().get(1).getSegmentName());
        assertEquals("OBR", m1.getSegments().get(2).getSegmentName());
        assertEquals("OBX", m1.getSegments().get(3).getSegmentName());
    }
}
