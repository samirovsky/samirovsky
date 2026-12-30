package io.github.samirovsky.career.application;

/// Draws one view of the career.
public interface DiagramRenderer {

    View view();

    String render(DiagramRequest request);
}
