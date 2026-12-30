package io.github.samirovsky.career.adapter.svg;

import static io.github.samirovsky.career.adapter.svg.Svg.format;

import io.github.samirovsky.career.adapter.svg.GrowthChart.Point;
import io.github.samirovsky.career.application.DiagramRenderer;
import io.github.samirovsky.career.application.DiagramRequest;
import io.github.samirovsky.career.application.Messages;
import io.github.samirovsky.career.application.View;
import io.github.samirovsky.career.domain.Chapter;
import io.github.samirovsky.career.domain.Skill;
import io.github.samirovsky.career.domain.Step;
import java.util.ArrayList;
import java.util.List;

/// Replays the career step by step while the bands of the skills it built grow.
public final class GrowthDiagram implements DiagramRenderer {

    private static final double SECONDS_PER_STEP = 2.4;
    private static final double SECONDS_OF_TRAVEL = 0.9;
    private static final double SECONDS_AT_END = 4;

    @Override
    public View view() {
        return View.GROWTH;
    }

    @Override
    public String render(DiagramRequest request) {
        var chart = GrowthChart.of(request.career(), request.isWide());
        var storyboard = new Storyboard(chart.stepCount() * SECONDS_PER_STEP + SECONDS_AT_END);
        var canvas = new Canvas(
                request.isWide() ? 882 : 380,
                request.isWide() ? 420 : 756,
                Palette.of(request.theme()),
                request.messages().language().isRightToLeft(),
                storyboard);

        drawBands(canvas, chart);
        drawVeil(canvas, chart);
        if (request.isWide()) {
            drawSkillNames(canvas, chart, request.messages());
            drawChapters(canvas, chart, request);
        } else {
            drawSkillLegend(canvas, chart, request.messages());
        }
        drawSteps(canvas, chart, request);
        Caption.drawConclusion(
                canvas,
                request.messages().get("growth.result.lead"),
                request.messages().get("growth.result.augmented"),
                chart.stepCount() * SECONDS_PER_STEP);
        drawPlayhead(canvas, chart);
        return canvas.toSvg(request.messages().get("view.growth"), describe(request));
    }

    private static void drawBands(Canvas canvas, GrowthChart chart) {
        for (Skill skill : Skill.values()) {
            canvas.filledPath("band", canvas.palette().band(skill), chart.band(skill));
        }
    }

    /// Fades the part of the chart that has not been replayed yet.
    private static void drawVeil(Canvas canvas, GrowthChart chart) {
        double length = chart.end() - chart.start() + 1;
        double depth = (chart.total(chart.stepCount()) + 1) * chart.unit();
        if (chart.wide()) {
            canvas.box("veil", "veil", chart.start(), chart.base() - depth, length, depth);
        } else {
            canvas.box("veil", "veil", chart.base(), chart.start(), depth, length);
        }
    }

    private static void drawSkillNames(Canvas canvas, GrowthChart chart, Messages messages) {
        int last = chart.stepCount();
        for (Skill skill : Skill.values()) {
            Point middle = chart.at(chart.end(), (chart.floor(skill, last) + chart.ceiling(skill, last)) / 2.0);
            canvas.text("strong", middle.x() + 14, middle.y() + 5, Anchor.START, messages.get("skill." + skill));
        }
    }

    private static void drawSkillLegend(Canvas canvas, GrowthChart chart, Messages messages) {
        for (Skill skill : Skill.values()) {
            double x = 16 + skill.ordinal() % 2 * 186;
            double y = chart.end() + 40 + skill.ordinal() / 2 * 30;
            canvas.swatch(canvas.palette().band(skill), x, y - 13, 16, 16);
            canvas.text("strong", x + 26, y, Anchor.START, messages.get("skill." + skill));
        }
    }

    private static void drawChapters(Canvas canvas, GrowthChart chart, DiagramRequest request) {
        int first = 1;
        for (Chapter chapter : request.career().chapters()) {
            int last = first + chapter.steps().size() - 1;
            double from = chart.time(first) - chart.spacing() / 2 + 4;
            double to = chart.time(last) + chart.spacing() / 2 - 4;
            canvas.path("span", format("M%.1f %.1fH%.1f", from, chart.base() + 50, to));
            String title = request.messages().get("chapter." + chapter.id());
            canvas.text("strong", (from + to) / 2, chart.base() + 69, Anchor.MIDDLE, title);
            first = last + 1;
        }
    }

    private static void drawSteps(Canvas canvas, GrowthChart chart, DiagramRequest request) {
        List<Step> steps = request.career().steps();
        for (int i = 0; i < steps.size(); i++) {
            Step step = steps.get(i);
            double from = i * SECONDS_PER_STEP;
            double to = from + SECONDS_PER_STEP;
            Point summit = chart.summit(i + 1);
            canvas.circle("node", summit.x(), summit.y(), 4);
            drawStepName(canvas, chart, i + 1, step);
            canvas.storyboard()
                    .highlight(
                            step.id(),
                            from,
                            to,
                            canvas.palette().muted(),
                            canvas.palette().accent());
            caption(step, request.messages()).drawScene(canvas, "scene-" + step.id(), from, to);
        }
    }

    private static void drawStepName(Canvas canvas, GrowthChart chart, int number, Step step) {
        Point foot = chart.at(chart.time(number), 0);
        if (chart.wide()) {
            int drop = number % 2 == 1 ? 20 : 38;
            canvas.path("tick", format("M%.1f %.1fv%d", foot.x(), foot.y() + 3, drop - 14));
            canvas.text(step.id(), "name", foot.x(), foot.y() + drop, Anchor.MIDDLE, step.name());
        } else {
            canvas.text(step.id(), "name", foot.x() - 8, foot.y() + 4, Anchor.END, step.name());
        }
    }

    private static Caption caption(Step step, Messages messages) {
        String key = "step." + step.id();
        return new Caption(
                step.name(),
                messages.get(key + ".role") + " · " + messages.get(key + ".years"),
                messages.get(key + ".achieved"),
                messages.get(key + ".gained"));
    }

    private static void drawPlayhead(Canvas canvas, GrowthChart chart) {
        int last = chart.stepCount();
        double duration = canvas.storyboard().duration();
        var horizontal = new ArrayList<Pose>();
        var vertical = new ArrayList<Pose>();
        var veil = new ArrayList<Pose>();
        for (int step = 0; step <= last + 1; step++) {
            boolean finish = step > last;
            double time = finish ? chart.end() : chart.time(step);
            Point point = finish ? chart.at(time, chart.total(last)) : chart.summit(step);
            double arrive = step == 0 ? 0 : (step - 1) * SECONDS_PER_STEP + SECONDS_OF_TRAVEL;
            double leave = finish ? duration : step * SECONDS_PER_STEP;
            horizontal.add(new Pose(arrive, leave, format("translateX(%.1fpx)", point.x())));
            vertical.add(new Pose(arrive, leave, format("translateY(%.1fpx)", point.y())));
            double hidden = (chart.end() - time) / (chart.end() - chart.start());
            veil.add(new Pose(arrive, leave, format("scale%s(%.4f)", chart.wide() ? "X" : "Y", hidden)));
        }
        canvas.group(
                "head-x",
                horizontal.getLast(),
                () -> canvas.group("head-y", vertical.getLast(), () -> canvas.circle("head", 0, 0, 8)));

        String steady = "linear";
        String followingTheCurve = "cubic-bezier(.5,0,.5,1)";
        canvas.storyboard().move("head-x", chart.wide() ? steady : followingTheCurve, horizontal);
        canvas.storyboard().move("head-y", chart.wide() ? followingTheCurve : steady, vertical);
        canvas.storyboard().move("veil", steady, veil);
        canvas.storyboard()
                .style(format(
                        "#veil{opacity:.8;transform-origin:%s}",
                        chart.wide() ? format("%.1fpx 0", chart.end() + 1) : format("0 %.1fpx", chart.end() + 1)));
    }

    private static String describe(DiagramRequest request) {
        return request.career().steps().stream()
                .map(step -> caption(step, request.messages()))
                .map(caption -> "%s, %s: %s (%s)."
                        .formatted(caption.title(), caption.role(), caption.achieved(), caption.gained()))
                .reduce((left, right) -> left + " " + right)
                .orElseThrow();
    }
}
