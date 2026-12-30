package io.github.samirovsky.career.adapter.svg;

/// The text in the top corner that explains the step being played.
record Caption(String title, String role, String achieved, String gained) {

    private static final int LEFT = 4;

    /// Appears while its step plays.
    void drawScene(Canvas canvas, String id, double from, double to) {
        canvas.group(id, "scene", () -> {
            canvas.text("big", LEFT, 28, Anchor.START, title);
            canvas.text("role", LEFT, 49, Anchor.START, role);
            canvas.text("did", LEFT, 75, Anchor.START, achieved);
            canvas.text("gain", LEFT, 97, Anchor.START, "+ " + gained);
        });
        canvas.storyboard().show(id, from, to);
    }

    /// Appears at the end of the loop, and permanently for readers who turn animations off.
    static void drawConclusion(Canvas canvas, String first, String second, double from) {
        String id = "conclusion";
        canvas.group(id, "conclusion", () -> {
            canvas.text("big", LEFT, 28, Anchor.START, first);
            canvas.text("big accent", LEFT, 60, Anchor.START, second);
        });
        canvas.storyboard().reveal(id, from);
    }
}
