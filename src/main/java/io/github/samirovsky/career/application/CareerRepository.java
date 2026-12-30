package io.github.samirovsky.career.application;

import io.github.samirovsky.career.domain.Career;

/// Provides the career and its wording.
public interface CareerRepository {

    Career career();

    Messages messages(Language language);
}
