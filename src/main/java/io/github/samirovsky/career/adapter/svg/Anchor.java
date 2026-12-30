package io.github.samirovsky.career.adapter.svg;

/// Which side of a text sits on its position, in reading direction.
enum Anchor {
    START("start"),
    MIDDLE("middle"),
    END("end");

    private final String value;

    Anchor(String value) {
        this.value = value;
    }

    String value() {
        return value;
    }
}
