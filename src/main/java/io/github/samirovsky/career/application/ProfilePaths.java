package io.github.samirovsky.career.application;

/// Where each published file lives, relative to the repository root.
public final class ProfilePaths {

    public static final String README = "README.md";

    private ProfilePaths() {}

    public static String diagram(View view, Language language, Format format, Theme theme) {
        return "assets/%s/%s-%s-%s.svg".formatted(language.code(), view.code(), format.code(), theme.code());
    }

    public static String page(View view, Language language) {
        return "views/%s/%s.md".formatted(language.code(), view.code());
    }
}
