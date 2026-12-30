package io.github.samirovsky.career.adapter.svg;

import java.util.Locale;

/// Locale-independent formatting for SVG and CSS.
final class Svg {

    private static final char LEFT_TO_RIGHT_ISOLATE = '\u2066';
    private static final char POP_ISOLATE = '\u2069';

    private Svg() {}

    static String format(String pattern, Object... values) {
        return String.format(Locale.ROOT, pattern, values);
    }

    /// Keeps figures such as `>90%` in left-to-right order inside right-to-left text.
    static String isolateLeftToRight(String text) {
        return LEFT_TO_RIGHT_ISOLATE + text + POP_ISOLATE;
    }

    static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
