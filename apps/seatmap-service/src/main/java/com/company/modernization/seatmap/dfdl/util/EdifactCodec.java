package com.company.modernization.seatmap.dfdl.util;

import java.nio.charset.Charset;
import java.util.Base64;
import java.util.Objects;

/**
 * Encode/decode ACE seat-map EDIFACT binaries using EBCDIC IBM037.
 */
public final class EdifactCodec {

    public static final String ENCODING_NAME = "IBM037";
    public static final Charset IBM037 = Charset.forName(ENCODING_NAME);

    private EdifactCodec() {
    }

    public static String toEdifact(byte[] binary) {
        Objects.requireNonNull(binary, "binary must not be null");
        return new String(binary, IBM037);
    }

    public static byte[] toBinary(String edifact) {
        Objects.requireNonNull(edifact, "edifact must not be null");
        return edifact.getBytes(IBM037);
    }

    public static String toBase64(byte[] binary) {
        Objects.requireNonNull(binary, "binary must not be null");
        return Base64.getEncoder().encodeToString(binary);
    }
}
