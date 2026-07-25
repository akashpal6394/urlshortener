package com.example.urlshortener.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Base64CodecTest {

    @Test
    void encodeDecodeRoundTrip() {
        long[] ids = {0, 1, 63, 64, 1000, 1_000_000, Long.MAX_VALUE / 2};
        for (long id : ids) {
            String code = Base64Codec.encode(id);
            long decoded = Base64Codec.decode(code);
            assertEquals(id, decoded, "Round trip failed for id=" + id);
        }
    }

    @Test
    void codesAreUrlSafe() {
        String code = Base64Codec.encode(123456789L);
        assertEquals(-1, code.indexOf('+'));
        assertEquals(-1, code.indexOf('/'));
        assertEquals(-1, code.indexOf('='));
    }

    @Test
    void shortIdsProduceShortCodes() {
        // id 1000 should encode to well under its decimal digit count for large ids
        String code = Base64Codec.encode(1_000_000_000L);
        assert code.length() <= 6;
    }
}
