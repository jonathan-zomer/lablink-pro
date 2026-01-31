package com.lablinkpro.lablink.protocol.hl7.model;

import java.util.List;

public class OBXSegment {

    private final Segment segment;

    public OBXSegment(Segment segment) {
        if (segment == null || !"OBX".equals(segment.getSegmentName())) {
            throw new IllegalArgumentException("Expected OBX segment");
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
        VALUE_TYPE(2),
        OBSERVATION_IDENTIFIER(3),
        OBSERVATION_SUB_ID(4),
        OBSERVATION_VALUE(5),
        UNITS(6),
        REFERENCES_RANGE(7),
        ABNORMAL_FLAGS(8),
        PROBABILITY(9),
        NATURE_OF_ABNORMAL_TEST(10),
        OBSERVE_RESULT_STATUS(11),
        DATE_LAST_OBSERVE_NORMAL_VALUES(12),
        USER_DEFINED_ACCESS_CHECKS(13),
        DATETIME_OF_THE_OBSERVATION(14),
        PRODUCERS_ID(15),
        RESPONSIBLE_OBSERVER(16),
        OBSERVATION_METHOD(17);

        private final int position;

        Fields(int position) {
            this.position = position;
        }

        public int position() {
            return position;
        }
    }
}
