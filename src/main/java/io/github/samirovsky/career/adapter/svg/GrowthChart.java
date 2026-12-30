package io.github.samirovsky.career.adapter.svg;

import static io.github.samirovsky.career.adapter.svg.Svg.format;

import io.github.samirovsky.career.domain.Career;
import io.github.samirovsky.career.domain.Skill;
import java.util.Arrays;

/// The geometry of the growth chart: time runs along one axis, skills pile up on the other.
///
/// The wide chart grows upwards from left to right. The narrow one grows sideways from top to bottom.
record GrowthChart(
        Career career,
        boolean wide,
        double start,
        double firstStep,
        double spacing,
        double end,
        double base,
        double unit) {

    static GrowthChart of(Career career, boolean wide) {
        return wide
                ? new GrowthChart(career, true, 4, 46, 48.5, 712, 346, 10)
                : new GrowthChart(career, false, 118, 144, 36, 640, 118, 9.6);
    }

    record Point(double x, double y) {

        String data() {
            return format("%.1f %.1f", x, y);
        }
    }

    int stepCount() {
        return career.steps().size();
    }

    /// Steps are counted from one; zero is the start of the chart.
    double time(int step) {
        return step == 0 ? start : firstStep + (step - 1) * spacing;
    }

    Point at(double time, double level) {
        return wide ? new Point(time, base - level * unit) : new Point(base + level * unit, time);
    }

    Point summit(int step) {
        return at(time(step), total(step));
    }

    int total(int step) {
        return Arrays.stream(Skill.values())
                .mapToInt(skill -> career.level(skill, step))
                .sum();
    }

    int floor(Skill skill, int step) {
        return Arrays.stream(Skill.values())
                .filter(other -> other.compareTo(skill) < 0)
                .mapToInt(other -> career.level(other, step))
                .sum();
    }

    int ceiling(Skill skill, int step) {
        return floor(skill, step) + career.level(skill, step);
    }

    /// The outline of a band: along its floor to the end, then back along its ceiling.
    String band(Skill skill) {
        int last = stepCount();
        var outline = new StringBuilder("M").append(at(start, 0).data());
        for (int step = 1; step <= last; step++) {
            outline.append(curve(step - 1, floor(skill, step - 1), step, floor(skill, step)));
        }
        outline.append("L").append(at(end, floor(skill, last)).data());
        outline.append("L").append(at(end, ceiling(skill, last)).data());
        outline.append("L").append(at(time(last), ceiling(skill, last)).data());
        for (int step = last; step > 0; step--) {
            outline.append(curve(step, ceiling(skill, step), step - 1, ceiling(skill, step - 1)));
        }
        return outline.append("Z").toString();
    }

    private String curve(int from, int fromLevel, int to, int toLevel) {
        double middle = (time(from) + time(to)) / 2;
        return "C%s %s %s"
                .formatted(
                        at(middle, fromLevel).data(),
                        at(middle, toLevel).data(),
                        at(time(to), toLevel).data());
    }
}
