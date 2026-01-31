package com.lablinkpro.lablink.protocol.hl7.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents a parsed HL7 segment line (e.g., "OBR|1|...").
 * Fields are split by the field separator (default '|').
 *
 * Note: getField(index) returns an empty string ("") when the index is out of range,
 * which helps avoid null checks during parsing.
 */
public class Segment {

    public static final char FIELD_SEPARATOR = '|';

    private final List<String> fields = new ArrayList<>();

    public Segment(String rawLine) {
        Objects.requireNonNull(rawLine, "rawLine");
        parse(rawLine);
    }

    private void parse(String rawLine) {
        StringBuilder current = new StringBuilder();
        for (int i = 0; i < rawLine.length(); i++) {
            char c = rawLine.charAt(i);
            if (c == FIELD_SEPARATOR) {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
    }

    public String getSegmentName() {
        return getField(0);
    }

    public String getField(int index) {
        if (index < 0) return null;
        if (index >= fields.size()) return "";
        return fields.get(index);
    }

    public void setField(int index, String value) {
        if (index < 0) throw new IllegalArgumentException("index must be >= 0");
        while (fields.size() <= index) {
            fields.add("");
        }
        fields.set(index, value == null ? "" : value);
    }

    public List<String> getFields() {
        return Collections.unmodifiableList(fields);
    }

    @Override
    public String toString() {
        return String.join(String.valueOf(FIELD_SEPARATOR), fields);
    }
}
