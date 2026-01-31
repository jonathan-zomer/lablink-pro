package com.lablinkpro.lablink.protocol.hl7.model;

import java.util.List;

public class MSHSegment {

    private final Segment segment;

    public MSHSegment(Segment segment) {
        if (segment == null || !"MSH".equals(segment.getSegmentName())) {
            throw new IllegalArgumentException("Expected MSH segment");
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
        int index = hl7FieldPosition - 1;
        return segment.getField(index);
    }

    public String getField(Fields field) {
        if (field == null) return null;
        if (field == Fields.FIELD_SEPARATOR) {
            return String.valueOf(Segment.FIELD_SEPARATOR);
        }
        // MSH-2 (ENCODING_CHARACTERS) is stored at index 1 in Segment,
        // so we apply a -1 offset to map the HL7 field position correctly.
        return segment.getField(field.position - 1);
    }

    public enum Fields {
        FIELD_SEPARATOR(1),
        ENCODING_CHARACTERS(2),
        SENDING_APPLICATION(3),
        SENDING_FACILITY(4),
        RECEIVING_APPLICATION(5),
        RECEIVING_FACILITY(6),
        DATETIME_MESSAGE(7),
        SECURITY(8),
        MESSAGE_TYPE(9),
        MESSAGE_CONTROL_ID(10),
        PROCESSING_ID(11),
        VERSION_ID(12),
        SEQUENCE_NUMBER(13),
        CONTINUATION_POINTER(14),
        ACCEPT_ACKNOWLEDGMENT_TYPE(15),
        APPLICATION_ACKNOWLEDGMENT_TYPE(16),
        COUNTRY_CODE(17),
        CHARACTER_SET(18),
        PRINCIPAL_LANGUAGE_OF_MESSAGE(19),
        ALTERNATE_CHARACTER_SET_HANDLING_SCHEME(20);

        private final int position;

        Fields(int position) {
            this.position = position;
        }

        public int position() {
            return position;
        }
    }
}
