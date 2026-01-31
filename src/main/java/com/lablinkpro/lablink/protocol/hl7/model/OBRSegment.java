package com.lablinkpro.lablink.protocol.hl7.model;

import java.util.List;

public class OBRSegment {

    private final Segment segment;

    public OBRSegment(Segment segment) {
        if (segment == null || !"OBR".equals(segment.getSegmentName())) {
            throw new IllegalArgumentException("Expected OBR segment");
        }
        this.segment = segment;
    }

    public Segment getSegment() {
        return segment;
    }

    public List<String> getRawFields() {
        return segment.getFields();
    }

    public String getField(int hl7FieldPosition) {
        // hl7FieldPosition is 1-based according to the HL7 specification.
        // For non-MSH segments, this position maps directly to the Segment index.
        if (hl7FieldPosition < 0) return null;
        if (hl7FieldPosition == 1) {
            return String.valueOf(Segment.FIELD_SEPARATOR);
        }
        return segment.getField(hl7FieldPosition);
    }

    public String getField(Fields field) {
        if (field == null) return null;
        return segment.getField(field.position);
    }

    public String getSampleId() {
        // OBR-3 é o principal
        String obr3 = getField(Fields.FILLER_ORDER_NUMBER); // OBR-3
        if (obr3 != null && !obr3.isBlank()) {
            return obr3;
        }
        // fallback: OBR-2
        String obr2 = getField(Fields.PLACER_ORDER_NUMBER); // OBR-2
        if (obr2 != null && !obr2.isBlank()) {
            return obr2;
        }
        return null;
    }

    public enum Fields {
        ID(1),
        PLACER_ORDER_NUMBER(2),
        FILLER_ORDER_NUMBER(3),
        UNIVERSAL_SERVICE_ID(4),
        PRIORITY(5),
        REQUESTED_DATETIME(6),
        OBSERVATION_DATETIME(7),
        OBSERVATION_END_DATETIME(8),
        COLLECTION_VOLUME(9),
        COLLECTOR_IDENTIFIER(10),
        SPECIMEN_ACTION_CODE(11),
        DANGER_CODE(12),
        RELEVANT_CLINICAL_INFO(13),
        SPECIMEN_RECEIVED_DATETIME(14),
        SPECIMEN_SOURCE(15),
        ORDERING_PROVIDER(16),
        ORDER_CALLBACK_PHONE_NUMBER(17),
        PLACER_FIELD_1(18),
        PLACER_FIELD_2(19),
        FILLER_FIELD_1(20),
        FILLER_FIELD_2(21),
        RESULT_RPT_STATUS_CHANGE_DATETIME(22),
        CHARGE_TO_PRACTICE(23),
        DIAGNOSTIC_SERV_SECT_ID(24),
        RESULT_STATUS(25),
        PARENT_RESULT(26),
        QUANTITY_TIMING(27),
        RESULT_COPIES_TO(28),
        PARENT(29),
        TRANSPORTATION_MODE(30),
        REASON_FOR_STUDY(31),
        PRINCIPAL_RESULT_INTERPRETER(32),
        ASSISTANT_RESULT_INTERPRETER(33),
        TECHNICIAN(34),
        TRANSCRIPTIONIST(35),
        SCHEDULED_DATETIME(36),
        NUMBER_OF_SAMPLE_CONTAINERS(37),
        TRANSPORT_LOGISTICS_OF_COLLECTED_SAMPLE(38),
        COLLECTOR_COMMENT(39),
        TRANSPORT_ARRANGEMENT_RESPONSABILITY(40),
        TRANSPORT_ARRANGED(41),
        ESCORT_REQUIRED(42),
        PLANNED_PATIENT_TRANSPORT_COMMENT(43),
        ORDERING_FACILITY_NAME(44),
        ORDERING_FACILLITY_ADDRESS(45),
        ORDERING_FACILITY_PHONE_NUMBER(46),
        ORDERING_PROVIDER_ADDRESS(47);

        private final int position;

        Fields(int position) {
            this.position = position;
        }

        public int position() {
            return position;
        }
    }
}
