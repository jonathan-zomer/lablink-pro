package com.lablinkpro.lablink.protocol.llp;

/**
 * Control characters used by HL7 MLLP (a.k.a. LLP).
 */
public final class LLP {

    private LLP() {}

    /** Start Block (VT - Vertical Tab, 0x0B) */
    public static final char SB = 0x0b;

    /** End Block (FS - File Separator, 0x1C) */
    public static final char EB = 0x1c;

    /** Carriage Return (CR, 0x0D) */
    public static final char CR = 0x0d;

    /** Line Feed (LF, 0x0A) */
    public static final char LF = 0x0a;
}
