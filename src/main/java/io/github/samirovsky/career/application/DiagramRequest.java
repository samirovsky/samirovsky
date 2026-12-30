package io.github.samirovsky.career.application;

import io.github.samirovsky.career.domain.Career;

/// What a renderer needs to draw one variant of a view.
public record DiagramRequest(Career career, Messages messages, Format format, Theme theme) {

    public boolean isWide() {
        return format == Format.WIDE;
    }
}
