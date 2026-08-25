package dev.matt.capslock;

import java.util.Locale;

public final class SentenceCapitalizer {
    private SentenceCapitalizer() {
    }

    public static String toLower(String input) {
        return input.toLowerCase(Locale.ROOT);
    }

    public static String capitalizeSentenceStarts(String input) {
        input = input.toLowerCase(Locale.ROOT);
        StringBuilder builder = new StringBuilder(input.length());
        boolean capitalizeNextLetter = true;

        for (int offset = 0; offset < input.length(); ) {
            int codePoint = input.codePointAt(offset);
            int nextOffset = offset + Character.charCount(codePoint);

            if (capitalizeNextLetter && Character.isLetter(codePoint)) {
                builder.append(input.substring(offset, nextOffset).toUpperCase(Locale.ROOT));
                capitalizeNextLetter = false;
            } else {
                builder.appendCodePoint(codePoint);
                if (Character.isLetter(codePoint)) {
                    capitalizeNextLetter = false;
                }
            }

            if (isSentenceTerminator(codePoint)) {
                capitalizeNextLetter = true;
            }

            offset = nextOffset;
        }

        return capitalizePronounI(builder.toString());
    }

    private static boolean isSentenceTerminator(int codePoint) {
        return codePoint == '.' || codePoint == '!' || codePoint == '?';
    }

    private static String capitalizePronounI(String input) {
        StringBuilder builder = new StringBuilder(input);

        for (int index = 0; index < builder.length(); index++) {
            if (builder.charAt(index) != 'i' || isWordLetter(builder, index - 1)) {
                continue;
            }

            int nextIndex = index + 1;
            if (nextIndex >= builder.length() || !continuesPronounI(builder, nextIndex)) {
                builder.setCharAt(index, 'I');
            }
        }

        return builder.toString();
    }

    private static boolean continuesPronounI(StringBuilder input, int index) {
        char next = input.charAt(index);
        if (!isApostrophe(next)) {
            return isWordLetter(input, index);
        }

        int suffixIndex = index + 1;
        if (matchesContractionSuffix(input, suffixIndex, "m")
            || matchesContractionSuffix(input, suffixIndex, "d")
            || matchesContractionSuffix(input, suffixIndex, "ll")
            || matchesContractionSuffix(input, suffixIndex, "ve")) {
            input.setCharAt(index - 1, 'I');
        }

        return true;
    }

    private static boolean matchesContractionSuffix(StringBuilder input, int start, String suffix) {
        int end = start + suffix.length();
        if (end > input.length() || isWordLetter(input, end)) {
            return false;
        }

        for (int offset = 0; offset < suffix.length(); offset++) {
            if (input.charAt(start + offset) != suffix.charAt(offset)) {
                return false;
            }
        }

        return true;
    }

    private static boolean isWordLetter(StringBuilder input, int index) {
        return index >= 0 && index < input.length() && Character.isLetter(input.charAt(index));
    }

    private static boolean isApostrophe(char character) {
        return character == '\'' || character == '’';
    }
}
