package io.github.samirovsky.career.application;

/// Writes the pages that hold the diagrams and the buttons between them.
public interface PageRenderer {

    String render(View view, Messages messages);

    /// Refreshes the generated part of the profile page and leaves the rest untouched.
    String refreshReadme(String readme, Messages messages);
}
