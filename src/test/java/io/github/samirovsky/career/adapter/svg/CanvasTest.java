package io.github.samirovsky.career.adapter.svg;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.samirovsky.career.application.Theme;
import org.junit.jupiter.api.Test;

class CanvasTest {

    @Test
    void right_to_left_languages_mirror_the_drawing_but_not_the_text() {
        assertThat(drawing(true))
                .contains("<g transform=\"matrix(-1 0 0 1 100 0)\">")
                .contains("transform=\"matrix(-1 0 0 1 10.0 20.0)\"")
                .contains("direction:rtl");
    }

    @Test
    void left_to_right_languages_are_drawn_as_laid_out() {
        assertThat(drawing(false))
                .contains("transform=\"matrix(1 0 0 1 10.0 20.0)\"")
                .contains("direction:ltr");
    }

    @Test
    void text_is_escaped() {
        assertThat(drawing(false)).contains("R&amp;D &lt;3");
    }

    private static String drawing(boolean rightToLeft) {
        var canvas = new Canvas(100, 50, Palette.of(Theme.LIGHT), rightToLeft, new Storyboard(1));
        canvas.text("body", 10, 20, Anchor.START, "R&D <3");
        return canvas.toSvg("Title", "Description");
    }
}
