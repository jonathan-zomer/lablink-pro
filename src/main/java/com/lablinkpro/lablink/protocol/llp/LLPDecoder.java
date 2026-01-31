package com.lablinkpro.lablink.protocol.llp;

import java.io.IOException;
import java.io.InputStream;

public interface LLPDecoder {

    /**
     * Reads from the stream until a complete frame is found and returns the HL7 payload
     * (without SB/EB/CR framing characters).
     */
    String nextMessage(InputStream inputStream) throws IOException;
}
