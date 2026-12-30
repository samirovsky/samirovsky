package io.github.samirovsky.career.adapter.svg;

import static io.github.samirovsky.career.adapter.svg.Svg.format;
import static java.util.stream.Collectors.joining;

import io.github.samirovsky.career.application.DiagramRenderer;
import io.github.samirovsky.career.application.DiagramRequest;
import io.github.samirovsky.career.application.Messages;
import io.github.samirovsky.career.application.View;
import io.github.samirovsky.career.domain.Actor;
import io.github.samirovsky.career.domain.Task;
import java.util.List;

/// Follows a change through the lanes of the team, the AI agents and the CI pipeline.
public final class WorkflowDiagram implements DiagramRenderer {

    private static final double SECONDS_PER_TASK = 2;
    private static final double SECONDS_OF_TRAVEL = 0.8;

    @Override
    public View view() {
        return View.WORKFLOW;
    }

    @Override
    public String render(DiagramRequest request) {
        List<Task> tasks = request.career().workflow();
        Lanes lanes = request.isWide() ? Lanes.WIDE : Lanes.NARROW;
        var canvas = new Canvas(
                request.isWide() ? 882 : 380,
                request.isWide() ? 292 : 44 + tasks.size() * 84,
                Palette.of(request.theme()),
                request.messages().language().isRightToLeft(),
                new Storyboard(tasks.size() * SECONDS_PER_TASK));
        drawLanes(canvas, lanes, tasks.size(), request.messages());
        for (int i = 1; i < tasks.size(); i++) {
            canvas.path("wire", lanes.link(tasks, i));
        }
        for (int i = 0; i < tasks.size(); i++) {
            drawTask(canvas, lanes, tasks, i, request.messages());
        }
        return canvas.toSvg(request.messages().get("view.workflow"), describe(tasks, request.messages()));
    }

    /// Lanes are rows on desktops and columns on phones; tasks advance along the other axis.
    private enum Lanes {
        WIDE(112, 62),
        NARROW(116, 56);

        private final double taskWidth;
        private final double taskHeight;

        Lanes(double taskWidth, double taskHeight) {
            this.taskWidth = taskWidth;
            this.taskHeight = taskHeight;
        }

        double centerX(Task task, int index) {
            return this == WIDE ? 190 + index * 126 : 64 + task.actor().ordinal() * 126;
        }

        double centerY(Task task, int index) {
            return this == WIDE ? 46 + task.actor().ordinal() * 100 : 82 + index * 84;
        }

        /// A curve from the previous task to this one.
        String link(List<Task> tasks, int index) {
            Task from = tasks.get(index - 1);
            Task to = tasks.get(index);
            double x1 = centerX(from, index - 1);
            double y1 = centerY(from, index - 1);
            double x2 = centerX(to, index);
            double y2 = centerY(to, index);
            return this == WIDE
                    ? format("M%1$.1f %2$.1fC%3$.1f %2$.1f %1$.1f %4$.1f %3$.1f %4$.1f", x1, y1, x2, y2)
                    : format("M%1$.1f %2$.1fC%1$.1f %4$.1f %3$.1f %2$.1f %3$.1f %4$.1f", x1, y1, x2, y2);
        }
    }

    private static void drawLanes(Canvas canvas, Lanes lanes, int taskCount, Messages messages) {
        for (Actor actor : Actor.values()) {
            String label = messages.get("actor." + actor);
            String style = actor == Actor.AGENTS ? "gain" : "strong";
            if (lanes == Lanes.WIDE) {
                double y = 4 + actor.ordinal() * 100;
                canvas.box("lane", 1, y, 880, 84);
                canvas.text(style, 16, y + 47, Anchor.START, label);
            } else {
                double x = 3 + actor.ordinal() * 126;
                canvas.box("lane", x, 1, 122, 38 + taskCount * 84);
                canvas.text(style, x + 61, 26, Anchor.MIDDLE, label);
            }
        }
    }

    private static void drawTask(Canvas canvas, Lanes lanes, List<Task> tasks, int index, Messages messages) {
        Task task = tasks.get(index);
        double start = index * SECONDS_PER_TASK;
        double arrival = start;
        if (index > 0) {
            String hop = "hop-" + task.id();
            canvas.path(hop, "hop", lanes.link(tasks, index));
            arrival = start + SECONDS_OF_TRAVEL;
            canvas.storyboard().travel(hop, start, arrival);
        }
        double x = lanes.centerX(task, index) - lanes.taskWidth / 2;
        double y = lanes.centerY(task, index) - lanes.taskHeight / 2;
        String label = messages.get("task." + task.id());
        long lineCount = label.lines().count();
        canvas.box("panel", x, y, lanes.taskWidth, lanes.taskHeight);
        canvas.box("glow-" + task.id(), "glow", x, y, lanes.taskWidth, lanes.taskHeight);
        canvas.storyboard().show("glow-" + task.id(), arrival, start + SECONDS_PER_TASK);
        double firstLine = lanes.centerY(task, index) + 5 - (lineCount - 1) * 8.5;
        canvas.text("body", lanes.centerX(task, index), firstLine, Anchor.MIDDLE, label);
    }

    private static String describe(List<Task> tasks, Messages messages) {
        return tasks.stream()
                .map(task -> "%s: %s."
                        .formatted(
                                messages.get("actor." + task.actor()),
                                messages.get("task." + task.id()).replace('\n', ' ')))
                .collect(joining(" "));
    }
}
