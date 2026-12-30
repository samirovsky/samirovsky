package io.github.samirovsky.career.application;

import java.util.Locale;

/// The angles from which a reader can look at the career.
public enum View {
    GROWTH,
    ARCHITECTURE,
    IMPACT,
    WORKFLOW;

    public String code() {
        return name().toLowerCase(Locale.ROOT);
    }
}
