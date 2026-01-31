package com.lablinkpro.lablink.protocol.hl7.parser;

import com.lablinkpro.lablink.protocol.hl7.model.Message;
import com.lablinkpro.lablink.protocol.hl7.model.MessageData;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MessageDataParserTest {

    private final MessageDataParser parser = new MessageDataParser();

    @Test
    void shouldGroupSinglePidSingleObrMultipleObx() {
        String hl7 = ""
                + "MSH|^~\\&|LIS|LAB|LABLINK|LAB|202601290900||ORU^R01|MSG00001|P|2.3\r"
                + "PID|1||123456^^^HOSP^MR||SILVA^JOAO\r"
                + "OBR|1|PLACER-001|SAMPLE-001|GLU^Glucose^L\r"
                + "OBX|1|NM|GLU^Glucose^L||95|mg/dL|70-110|N|||F\r"
                + "OBX|2|NM|WBC^Leukocytes^L||7.1|10^3/uL|4.0-11.0|N|||F\r";

        Message msg = Message.fromDecoded(hl7);
        MessageData data = parser.decode(msg);

        assertThat(data.getMsh()).isNotNull();

        assertThat(data.getPatients()).hasSize(1);
        MessageData.PatientGroup p = data.getPatients().get(0);
        assertThat(p.getPid()).isNotNull();

        assertThat(p.getObservations()).hasSize(1);
        MessageData.ObservationGroup o = p.getObservations().get(0);
        assertThat(o.getObr()).isNotNull();

        // OBR-3 = sampleId (filler)
        assertThat(o.getObr().getSampleId()).isEqualTo("SAMPLE-001");

        assertThat(o.getResults()).hasSize(2);
    }

    @Test
    void shouldSupportMultiplePidAndMultipleObr() {
        String hl7 = ""
                + "MSH|^~\\&|LIS|LAB|LABLINK|LAB|202601290900||ORU^R01|MSG00002|P|2.3\r"
                // Paciente 1
                + "PID|1||P1^^^HOSP^MR||SILVA^JOAO\r"
                + "OBR|1|PLACER-001|SAMPLE-P1-A|GLU^Glucose^L\r"
                + "OBX|1|NM|GLU^Glucose^L||95|mg/dL|70-110|N|||F\r"
                + "OBR|2|PLACER-002|SAMPLE-P1-B|WBC^Leukocytes^L\r"
                + "OBX|1|NM|WBC^Leukocytes^L||7.1|10^3/uL|4.0-11.0|N|||F\r"
                // Paciente 2
                + "PID|2||P2^^^HOSP^MR||SOUZA^MARIA\r"
                + "OBR|1|PLACER-003|SAMPLE-P2-A|CRP^C-Reactive Protein^L\r"
                + "OBX|1|NM|CRP^C-Reactive Protein^L||1.2|mg/L|0.0-5.0|N|||F\r";

        Message msg = Message.fromDecoded(hl7);
        MessageData data = parser.decode(msg);

        assertThat(data.getMsh()).isNotNull();
        assertThat(data.getPatients()).hasSize(2);

        MessageData.PatientGroup p1 = data.getPatients().get(0);
        MessageData.PatientGroup p2 = data.getPatients().get(1);

        assertThat(p1.getObservations()).hasSize(2);
        assertThat(p2.getObservations()).hasSize(1);

        assertThat(p1.getObservations().get(0).getObr().getSampleId()).isEqualTo("SAMPLE-P1-A");
        assertThat(p1.getObservations().get(0).getResults()).hasSize(1);

        assertThat(p1.getObservations().get(1).getObr().getSampleId()).isEqualTo("SAMPLE-P1-B");
        assertThat(p1.getObservations().get(1).getResults()).hasSize(1);

        assertThat(p2.getObservations().get(0).getObr().getSampleId()).isEqualTo("SAMPLE-P2-A");
        assertThat(p2.getObservations().get(0).getResults()).hasSize(1);
    }
}

