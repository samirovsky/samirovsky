package io.github.samirovsky.career.adapter.svg;

import static io.github.samirovsky.career.adapter.svg.Svg.escape;
import static io.github.samirovsky.career.adapter.svg.Svg.format;

/// Draws shapes and text, then assembles the SVG document.
///
/// Diagrams are always laid out left to right. For right-to-left languages the canvas mirrors the whole drawing and
/// flips each text back, so no diagram has to care about direction.
final class Canvas {

    private static final double LINE_HEIGHT = 1.3;

    private final int width;
    private final int height;
    private final Palette palette;
    private final boolean mirrored;
    private final Storyboard storyboard;
    private final StringBuilder body = new StringBuilder();

    Canvas(int width, int height, Palette palette, boolean mirrored, Storyboard storyboard) {
        this.width = width;
        this.height = height;
        this.palette = palette;
        this.mirrored = mirrored;
        this.storyboard = storyboard;
    }

    Palette palette() {
        return palette;
    }

    Storyboard storyboard() {
        return storyboard;
    }

    void path(String style, String data) {
        body.append("<path class=\"%s\" d=\"%s\"/>\n".formatted(style, data));
    }

    void path(String id, String style, String data) {
        body.append("<path id=\"%s\" class=\"%s\" pathLength=\"100\" d=\"%s\"/>\n".formatted(id, style, data));
    }

    void filledPath(String style, String fill, String data) {
        body.append("<path class=\"%s\" fill=\"%s\" d=\"%s\"/>\n".formatted(style, fill, data));
    }

    void circle(String style, double x, double y, double radius) {
        body.append(format("<circle class=\"%s\" cx=\"%.1f\" cy=\"%.1f\" r=\"%.1f\"/>\n", style, x, y, radius));
    }

    void box(String style, double x, double y, double w, double h) {
        body.append(format(
                "<rect class=\"%s\" x=\"%.1f\" y=\"%.1f\" width=\"%.1f\" height=\"%.1f\" rx=\"6\"/>\n",
                style, x, y, w, h));
    }

    void box(String id, String style, double x, double y, double w, double h) {
        body.append(format(
                "<rect id=\"%s\" class=\"%s\" x=\"%.1f\" y=\"%.1f\" width=\"%.1f\" height=\"%.1f\" rx=\"6\"/>\n",
                id, style, x, y, w, h));
    }

    void swatch(String fill, double x, double y, double w, double h) {
        body.append(format(
                "<rect fill=\"%s\" x=\"%.1f\" y=\"%.1f\" width=\"%.1f\" height=\"%.1f\" rx=\"3\"/>\n",
                fill, x, y, w, h));
    }

    void text(String style, double x, double y, Anchor anchor, String text) {
        writeText("", style, x, y, anchor, text);
    }

    void text(String id, String style, double x, double y, Anchor anchor, String text) {
        writeText(" id=\"%s\"".formatted(id), style, x, y, anchor, text);
    }

    /// Groups whatever the content draws under one id, so it can be animated as a whole.
    void group(String id, String style, Runnable content) {
        body.append("<g id=\"%s\" class=\"%s\">\n".formatted(id, style));
        content.run();
        body.append("</g>\n");
    }

    void group(String id, Pose rest, Runnable content) {
        body.append("<g id=\"%s\" style=\"transform:%s\">\n".formatted(id, rest.transform()));
        content.run();
        body.append("</g>\n");
    }

    String toSvg(String title, String description) {
        String direction = mirrored ? "matrix(-1 0 0 1 %d 0)".formatted(width) : "matrix(1 0 0 1 0 0)";
        return """
                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 %1$d %2$d" width="%1$d" height="%2$d" role="img" aria-labelledby="t d">
                <title id="t">%3$s</title>
                <desc id="d">%4$s</desc>
                <style>
                %5$s@media (prefers-reduced-motion:no-preference){
                %6$s}
                </style>
                <g transform="%7$s">
                %8$s</g>
                </svg>
                """.formatted(
                        width,
                        height,
                        escape(title),
                        escape(description),
                        Stylesheet.of(palette, mirrored),
                        storyboard.css(),
                        direction,
                        body);
    }

    private void writeText(String id, String style, double x, double y, Anchor anchor, String text) {
        String[] lines = text.split("\n");
        for (int i = 0; i < lines.length; i++) {
            body.append(format(
                    "<text%s class=\"%s\" transform=\"matrix(%d 0 0 1 %.1f %.1f)\" dy=\"%.2fem\" text-anchor=\"%s\">%s</text>\n",
                    i == 0 ? id : "",
                    style,
                    mirrored ? -1 : 1,
                    x,
                    y,
                    i * LINE_HEIGHT,
                    anchor.value(),
                    escape(lines[i])));
        }
    }
}
