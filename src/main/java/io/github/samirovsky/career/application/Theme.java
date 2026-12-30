package io.github.samirovsky.career.application;

import java.util.Locale;

/// GitHub's colour schemes.
public enum Theme {
    LIGHT,
    DARK;

    public String code() {
        return name().toLowerCase(Locale.ROOT);
    }
}
