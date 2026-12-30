package io.github.samirovsky.career.adapter.svg;

import io.github.samirovsky.career.application.Theme;
import java.util.List;

/// The colours of a theme. Bands go from cool foundations to warm leadership and AI.
record Palette(String page, String text, String muted, String line, String panel, String accent, List<String> bands) {

    private static final Palette LIGHT = new Palette(
            "#ffffff",
            "#1f2328",
            "#59636e",
            "#aeb7c0",
            "#f6f8fa",
            "#b93815",
            List.of("#c9d3dc", "#a3b8c9", "#7898ae", "#4b7590", "#e39b78", "#b93815"));

    private static final Palette DARK = new Palette(
            "#0d1117",
            "#f0f6fc",
            "#9198a1",
            "#4a525c",
            "#151b23",
            "#ff9a5c",
            List.of("#2f3b48", "#40586c", "#577890", "#7a9db5", "#c2693f", "#ff9a5c"));

    static Palette of(Theme theme) {
        return switch (theme) {
            case LIGHT -> LIGHT;
            case DARK -> DARK;
        };
    }

    String band(Enum<?> level) {
        return bands.get(level.ordinal());
    }
}
