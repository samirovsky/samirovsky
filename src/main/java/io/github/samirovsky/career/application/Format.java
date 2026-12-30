package io.github.samirovsky.career.application;

import java.util.Locale;

/// The shapes a diagram is drawn in: wide for desktops, narrow for phones.
public enum Format {
    WIDE,
    NARROW;

    public String code() {
        return name().toLowerCase(Locale.ROOT);
    }
}
