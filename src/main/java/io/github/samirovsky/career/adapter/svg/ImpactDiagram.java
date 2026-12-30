package io.github.samirovsky.career.adapter.svg;

import static io.github.samirovsky.career.adapter.svg.Svg.isolateLeftToRight;
import static java.util.stream.Collectors.joining;

import io.github.samirovsky.career.application.DiagramRenderer;
import io.github.samirovsky.career.application.DiagramRequest;
import io.github.samirovsky.career.application.Messages;
import io.github.samirovsky.career.application.View;
import io.github.samirovsky.career.domain.Result;
import java.util.List;
import java.util.stream.IntStream;

/// Draws each result to scale, one mark per unit.
public final class ImpactDiagram implements DiagramRenderer {

    private static final double SECONDS_PER_RESULT = 1.6;
    private static final double SECONDS_AT_END = 6;

    @Override
    public View view() {
        return View.IMPACT;
    }

    @Override
    public String render(DiagramRequest request) {
        List<Result> results = request.career().results();
        var canvas = new Canvas(
                request.isWide() ? 882 : 380,
                request.isWide() ? 316 : results.size() * 176,
                Palette.of(request.theme()),
                request.messages().language().isRightToLeft(),
                new Storyboard(results.size() * SECONDS_PER_RESULT + SECONDS_AT_END));
        for (int i = 0; i < results.size(); i++) {
            double start = i * SECONDS_PER_RESULT;
            if (request.isWide()) {
                int x = 4 + i * 226;
                drawMarks(canvas, results.get(i), new Frame(x, 62, 180, 160), start);
                drawWords(canvas, results.get(i), request.messages(), x, 44, 252);
            } else {
                int y = i * 176;
                drawMarks(canvas, results.get(i), new Frame(6, y + 10, 150, 146), start);
                drawWords(canvas, results.get(i), request.messages(), 180, y + 52, y + 84);
            }
        }
        return canvas.toSvg(request.messages().get("view.impact"), describe(results, request.messages()));
    }

    private record Frame(double x, double y, double width, double height) {}

    private static void drawWords(
            Canvas canvas, Result result, Messages messages, double x, double figureY, double nameY) {
        canvas.text("figure", x, figureY, Anchor.START, isolateLeftToRight(result.figure()));
        canvas.text("gain", x, nameY, Anchor.START, result.name());
        canvas.text("body", x, nameY + 22, Anchor.START, messages.get("result." + result.id()));
    }

    private static void drawMarks(Canvas canvas, Result result, Frame frame, double start) {
        if (result.comparesWithBaseline()) {
            drawComparison(canvas, result, frame, start);
        } else {
            drawGrid(canvas, result, frame, start);
        }
    }

    /// Two columns of blocks: the baseline, then the result.
    private static void drawComparison(Canvas canvas, Result result, Frame frame, double start) {
        double pitch = frame.height() / result.total();
        for (int block = 0; block < result.baseline(); block++) {
            canvas.box("slot", frame.x(), frame.y() + frame.height() - (block + 1) * pitch, 56, pitch - 4);
        }
        for (int block = 0; block < result.total(); block++) {
            double y = frame.y() + frame.height() - (block + 1) * pitch;
            String id = "mark-%s-%d".formatted(result.id(), block);
            canvas.box("slot", frame.x() + 72, y, 56, pitch - 4);
            canvas.box(id, "mark", frame.x() + 72, y, 56, pitch - 4);
            canvas.storyboard().reveal(id, start + SECONDS_PER_RESULT * block / result.total());
        }
    }

    /// A grid of dots, revealed row by row.
    private static void drawGrid(Canvas canvas, Result result, Frame frame, double start) {
        int columns = columnsOf(result.total());
        int rows = result.total() / columns;
        double pitch = Math.min(frame.width() / columns, frame.height() / rows);
        for (int row = 0; row < rows; row++) {
            int first = row * columns;
            drawRow(canvas, "slot", frame, pitch, row, columns, Math.min(first + columns, result.total()));
            if (first < result.highlighted()) {
                String id = "marks-%s-%d".formatted(result.id(), row);
                int currentRow = row;
                canvas.group(
                        id,
                        "marks",
                        () -> drawRow(
                                canvas,
                                "mark",
                                frame,
                                pitch,
                                currentRow,
                                columns,
                                Math.min(first + columns, result.highlighted())));
                canvas.storyboard().reveal(id, start + SECONDS_PER_RESULT * row / rows);
            }
        }
    }

    /// The smallest divisor that makes the grid at least as wide as it is high, so that every row is full.
    private static int columnsOf(int total) {
        return IntStream.rangeClosed(1, total)
                .filter(columns -> total % columns == 0 && columns * columns >= total)
                .findFirst()
                .orElseThrow();
    }

    private static void drawRow(Canvas canvas, String style, Frame frame, double pitch, int row, int columns, int end) {
        for (int index = row * columns; index < end; index++) {
            double x = frame.x() + (index % columns + 0.5) * pitch;
            canvas.circle(style, x, frame.y() + (row + 0.5) * pitch, pitch * 0.36);
        }
    }

    private static String describe(List<Result> results, Messages messages) {
        return results.stream()
                .map(result -> "%s: %s %s."
                        .formatted(
                                result.name(),
                                result.figure(),
                                messages.get("result." + result.id()).replace('\n', ' ')))
                .collect(joining(" "));
    }
}
