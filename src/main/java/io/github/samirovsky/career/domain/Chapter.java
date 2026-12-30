package io.github.samirovsky.career.domain;

import java.util.List;

/// A period of the career with a single theme.
public record Chapter(String id, List<Step> steps) {

    public Chapter {
        steps = List.copyOf(steps);
    }
}
