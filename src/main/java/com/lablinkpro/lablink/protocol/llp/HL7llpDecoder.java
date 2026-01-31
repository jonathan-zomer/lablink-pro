package com.lablinkpro.lablink.protocol.llp;

import java.io.IOException;
import java.io.InputStream;

/**
 * HL7 MLLP (a.k.a. LLP) decoder.
 *
 * Expected frame format:
 *   SB (VT, 0x0B) + payload + EB (FS, 0x1C) + CR (0x0D)
 *
 * This decoder returns only the HL7 payload (without SB/EB/CR).
 */
public class HL7llpDecoder implements LLPDecoder {

    @Override
    public String nextMessage(InputStream inputStream) throws IOException {
        StringBuilder payload = new StringBuilder();

        boolean started = false;
        int b;
        while ((b = inputStream.read()) != -1) {
            char c = (char) b;

            // Ignore all bytes until the start block (SB).
            if (!started) {
                if (c == LLP.SB) {
                    started = true;
                }
                continue;
            }

            // End block marks the end of payload; MLLP expects a trailing CR.
            if (c == LLP.EB) {
                int next = inputStream.read();
                if (next == -1) {
                    break; // EOF after EB: incomplete frame
                }

                if (((char) next) != LLP.CR) {
                    // Tolerant mode: if EB is not followed by CR, treat it as part of the payload and keep reading.
                    payload.append(c).append((char) next);
                    continue;
                }

                return payload.toString();
            }

            payload.append(c);
        }

        // No EB+CR found: return what was accumulated (useful for tests or diagnostics).
        return payload.toString();
    }
}
