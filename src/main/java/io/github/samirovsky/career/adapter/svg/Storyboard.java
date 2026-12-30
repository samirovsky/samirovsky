package io.github.samirovsky.career.adapter.svg;

import static io.github.samirovsky.career.adapter.svg.Svg.format;

import java.util.List;

/// Collects the CSS animations of a diagram, all looping over the same duration.
final class Storyboard {

    private static final double FADE = 0.25;

    private final double duration;
    private final StringBuilder css = new StringBuilder();

    Storyboard(double duration) {
        this.duration = duration;
    }

    double duration() {
        return duration;
    }

    /// Shows an element only between two moments.
    void show(String id, double from, double to) {
        define(id, "linear", stateBetween(from, to, "opacity:0", "opacity:1"));
    }

    /// Keeps an element hidden until a moment, then shows it until the loop ends.
    void reveal(String id, double from) {
        show(id, from, duration);
    }

    /// Changes the text colour between two moments.
    void highlight(String id, double from, double to, String rest, String active) {
        define(id, "linear", stateBetween(from, to, "fill:" + rest, "fill:" + active));
    }

    /// Moves an element through a series of poses.
    void move(String id, String easing, List<Pose> poses) {
        var frames = new StringBuilder();
        for (Pose pose : poses) {
            frames.append(format(
                    "%.2f%%,%.2f%%{transform:%s}", percent(pose.arrive()), percent(pose.leave()), pose.transform()));
        }
        define(id, easing, frames.toString());
    }

    /// Sends a short dash along a path whose length is normalised to 100.
    void travel(String id, double from, double to) {
        define(
                id,
                "linear",
                format(
                        "0%%,%1$.2f%%{opacity:0;stroke-dashoffset:22}%2$.2f%%{opacity:1;stroke-dashoffset:22}"
                                + "%3$.2f%%{opacity:1;stroke-dashoffset:-100}%4$.2f%%,100%%{opacity:0;stroke-dashoffset:-100}",
                        percent(from), percent(from) + 0.01, percent(to), percent(to) + 0.01));
    }

    /// Adds a rule that only applies while the diagram is animated.
    void style(String rule) {
        css.append(rule).append('\n');
    }

    String css() {
        return css.toString();
    }

    private String stateBetween(double from, double to, String rest, String active) {
        String before = from <= 0 ? "0%" : format("0%%,%.2f%%", percent(from));
        String after = to >= duration ? "100%" : format("%.2f%%,100%%", percent(to));
        String during = format("%.2f%%,%.2f%%", percent(from + FADE), percent(to - FADE));
        return "%s{%s}%s{%s}%s{%s}".formatted(before, rest, during, active, after, rest);
    }

    private void define(String id, String easing, String frames) {
        css.append("@keyframes %s{%s}\n".formatted(id, frames));
        css.append(format("#%1$s{animation:%1$s %2$.1fs %3$s infinite}\n", id, duration, easing));
    }

    private double percent(double second) {
        return 100 * second / duration;
    }
}
