package io.github.samirovsky.career.adapter.svg;

import java.util.Locale;

/// Locale-independent formatting for SVG and CSS.
final class Svg {

    private Svg() {}

    static String format(String pattern, Object... values) {
        return String.format(Locale.ROOT, pattern, values);
    }

    static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
