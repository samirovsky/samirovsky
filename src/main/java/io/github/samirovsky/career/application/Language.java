package io.github.samirovsky.career.application;

import java.util.Locale;

/// The languages the profile is published in.
public enum Language {
    EN("English", false),
    FR("Français", false),
    AR("العربية", true),
    ZH("中文", false);

    private final String nativeName;
    private final boolean rightToLeft;

    Language(String nativeName, boolean rightToLeft) {
        this.nativeName = nativeName;
        this.rightToLeft = rightToLeft;
    }

    public String nativeName() {
        return nativeName;
    }

    public boolean isRightToLeft() {
        return rightToLeft;
    }

    public String code() {
        return name().toLowerCase(Locale.ROOT);
    }
}
