package io.github.samirovsky.career.domain;

/// A measured outcome: `highlighted` units out of `total`, next to an optional `baseline` to compare with.
public record Result(String id, String name, String figure, int highlighted, int total, int baseline) {

    public Result {
        if (highlighted < 1 || highlighted > total || baseline < 0) {
            throw new IllegalArgumentException("Inconsistent units for result " + id);
        }
    }

    public boolean comparesWithBaseline() {
        return baseline > 0;
    }
}
