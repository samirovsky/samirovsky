package io.github.samirovsky.career.domain;

import java.util.Set;

/// One position or degree, and the skills it built.
public record Step(String id, String name, Set<Skill> builds) {

    public Step {
        builds = Set.copyOf(builds);
    }
}
