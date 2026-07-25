package com.example.urlshortener.util;

/**
 * Converts a numeric ID into a short, URL-safe "Base64" code and back.
 *
 * This is NOT java.util.Base64 (which encodes raw bytes and uses '+' and '/',
 * which are unsafe in URLs). Instead this treats the ID as a plain integer and
 * re-expresses it in a base-64 positional numeral system, the same way you'd
 * convert a decimal number to hexadecimal, but with a 64-symbol alphabet.
 *
 * Example: id 1  -> "b"
 *          id 64 -> "ba"
 *          id 1_000_000 -> "EPBB" (approx 4-5 chars, versus 7 digits decimal)
 */
public final class Base64Codec {

    // 64 URL-safe symbols: A-Z (26) + a-z (26) + 0-9 (10) + '-' + '_' = 64
    private static final String ALPHABET =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_";
    private static final int BASE = ALPHABET.length(); // 64

    private Base64Codec() {
    }

    public static String encode(long id) {
        if (id == 0) {
            return String.valueOf(ALPHABET.charAt(0));
        }
        if (id < 0) {
            throw new IllegalArgumentException("id must be non-negative: " + id);
        }

        StringBuilder sb = new StringBuilder();
        while (id > 0) {
            int remainder = (int) (id % BASE);
            sb.append(ALPHABET.charAt(remainder));
            id /= BASE;
        }
        return sb.reverse().toString();
    }

    public static long decode(String code) {
        long result = 0;
        for (char c : code.toCharArray()) {
            int index = ALPHABET.indexOf(c);
            if (index == -1) {
                throw new IllegalArgumentException("Invalid character in short code: " + c);
            }
            result = result * BASE + index;
        }
        return result;
    }
}
