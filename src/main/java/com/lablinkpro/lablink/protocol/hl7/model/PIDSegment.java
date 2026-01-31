package com.lablinkpro.lablink.protocol.hl7.model;

import java.util.List;

public class PIDSegment {

    private final Segment segment;

    public PIDSegment(Segment segment) {
        if (segment == null || !"PID".equals(segment.getSegmentName())) {
            throw new IllegalArgumentException("Expected PID segment");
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

    public enum Fields {
        ID(1),
        PATIENT_ID(2),
        PATIENT_IDENTIFIER_LIST(3),
        ALTERNATE_PATIENT_ID(4),
        PATIENT_NAME(5),
        MOTHER_NAME(6),
        DATETIME_OF_BIRTH(7),
        SEX(8),
        PATIENT_ALIAS(9),
        RACE(10),
        PATIENT_ADRESS(11),
        COUNTRY_CODE(12),
        PHONE_NUMBER_HOME(13),
        PHONE_NUMBER_BUSINESS(14),
        PRIMARY_LANGUAGE(15),
        MARITAL_STATUS(16),
        RELIGION(17),
        PATIENT_ACCOUNT_NUMBER(18),
        SSN_NUMBER_PATIENT(19),
        DRIVERS_LICENSE_NUMBER(20),
        MOTHER_IDENTIFIER(21),
        ETHNIC_GROUP(22),
        BIRTH_PLACE(23),
        MULTIPLE_BIRTH_INDICATOR(24),
        BIRTH_ORDER(25),
        CITIZENSHIP(26),
        VETERANS_MILITARY_STATUS(27),
        NATIONALITY(28),
        PATIENT_DEATH_DATETIME(29),
        PATIENT_DEATH_INDICATOR(30);

        private final int position;

        Fields(int position) {
            this.position = position;
        }

        public int position() {
            return position;
        }
    }
}
