package com.lablinkpro.lablink.protocol.hl7.model;

import com.lablinkpro.lablink.protocol.llp.LLP;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Message {

    private final List<Segment> segments;

    private Message(List<Segment> segments) {
        this.segments = segments;
    }

    public static Message fromDecoded(String decodedHl7) {
        Objects.requireNonNull(decodedHl7, "decodedHl7");

        // Normalize segment separators: convert CRLF and LF into CR
        String normalized = decodedHl7
                .replace(String.valueOf(LLP.CR) + LLP.LF, String.valueOf(LLP.CR))
                .replace(String.valueOf(LLP.LF), String.valueOf(LLP.CR));

        List<Segment> segs = new ArrayList<>();

        int start = 0;
        int end;
        while ((end = normalized.indexOf(LLP.CR, start)) >= 0) {
            if (end != start) {
                String line = normalized.substring(start, end);
                if (!line.isBlank()) {
                    segs.add(new Segment(line));
                }
            }
            start = end + 1; // move past CR
        }

        // Handle the last segment when the message does not end with a final CR
        if (start < normalized.length()) {
            String line = normalized.substring(start);
            if (!line.isBlank()) {
                segs.add(new Segment(line));
            }
        }

        return new Message(segs);
    }

    public List<Segment> getSegments() {
        return Collections.unmodifiableList(segments);
    }
}
