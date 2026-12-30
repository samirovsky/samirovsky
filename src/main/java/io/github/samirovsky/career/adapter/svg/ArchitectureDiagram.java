package io.github.samirovsky.career.adapter.svg;

import static java.util.stream.Collectors.joining;

import io.github.samirovsky.career.application.DiagramRenderer;
import io.github.samirovsky.career.application.DiagramRequest;
import io.github.samirovsky.career.application.Messages;
import io.github.samirovsky.career.application.View;
import io.github.samirovsky.career.domain.Layer;
import io.github.samirovsky.career.domain.SoftwareSystem;
import java.util.Arrays;
import java.util.List;

/// Crosses the systems I worked on with the layers of their architecture.
public final class ArchitectureDiagram implements DiagramRenderer {

    private static final double SECONDS_PER_SYSTEM = 2.6;

    @Override
    public View view() {
        return View.ARCHITECTURE;
    }

    @Override
    public String render(DiagramRequest request) {
        List<SoftwareSystem> systems = request.career().systems();
        var canvas = new Canvas(
                request.isWide() ? 882 : 380,
                request.isWide() ? 356 : 112 + systems.size() * 82,
                Palette.of(request.theme()),
                request.messages().language().isRightToLeft(),
                new Storyboard(systems.size() * SECONDS_PER_SYSTEM));
        if (request.isWide()) {
            drawMatrix(canvas, systems, request.messages());
        } else {
            drawList(canvas, systems, request.messages());
        }
        return canvas.toSvg(request.messages().get("view.architecture"), describe(systems, request.messages()));
    }

    private static void drawMatrix(Canvas canvas, List<SoftwareSystem> systems, Messages messages) {
        int left = 142;
        int top = 64;
        int columnWidth = 105;
        int rowHeight = 48;
        for (Layer layer : Layer.values()) {
            int y = top + layer.ordinal() * rowHeight;
            canvas.swatch(canvas.palette().band(layer), 1, y + 4, 6, rowHeight - 8);
            canvas.text("strong", 16, y + 29, Anchor.START, messages.get("layer." + layer));
        }
        for (int i = 0; i < systems.size(); i++) {
            SoftwareSystem system = systems.get(i);
            int x = left + i * columnWidth;
            double from = i * SECONDS_PER_SYSTEM;
            double to = from + SECONDS_PER_SYSTEM;
            canvas.text("strong", x + columnWidth / 2.0, top - 10, Anchor.MIDDLE, system.name());
            for (Layer layer : Layer.values()) {
                drawCell(canvas, system.technologies(layer), layer, x + 3, top + layer.ordinal() * rowHeight + 3);
            }
            String column = "column-" + system.id();
            canvas.box(column, "glow", x, top - 28, columnWidth, 28 + Layer.values().length * rowHeight + 2);
            canvas.storyboard().show(column, from, to);
            String scene = "scene-" + system.id();
            canvas.group(
                    scene,
                    "scene",
                    () -> canvas.text("did", 4, 22, Anchor.START, messages.get("system." + system.id())));
            canvas.storyboard().show(scene, from, to);
        }
    }

    private static void drawCell(Canvas canvas, List<String> technologies, Layer layer, double x, double y) {
        double width = 99;
        double height = 42;
        if (technologies.isEmpty()) {
            canvas.circle("slot", x + width / 2, y + height / 2, 2);
            return;
        }
        canvas.box("panel", x, y, width, height);
        canvas.swatch(canvas.palette().band(layer), x, y, 5, height);
        double firstLine = y + height / 2 + 4 - (technologies.size() - 1) * 8;
        canvas.text("name", x + width / 2 + 2, firstLine, Anchor.MIDDLE, String.join("\n", technologies));
    }

    private static void drawList(Canvas canvas, List<SoftwareSystem> systems, Messages messages) {
        for (int i = 0; i < systems.size(); i++) {
            SoftwareSystem system = systems.get(i);
            int y = i * 82;
            double from = i * SECONDS_PER_SYSTEM;
            canvas.box("row-" + system.id(), "glow", 1, y + 1, 378, 76);
            canvas.storyboard().show("row-" + system.id(), from, from + SECONDS_PER_SYSTEM);
            canvas.text("strong", 12, y + 24, Anchor.START, system.name());
            canvas.text("body", 12, y + 44, Anchor.START, messages.get("system." + system.id()));
            canvas.text("name", 12, y + 64, Anchor.START, mainTechnologies(system));
            for (Layer layer : Layer.values()) {
                double x = 238 + layer.ordinal() * 22;
                if (system.technologies(layer).isEmpty()) {
                    canvas.circle("slot", x + 8, y + 19, 2);
                } else {
                    canvas.swatch(canvas.palette().band(layer), x, y + 11, 16, 16);
                }
            }
        }
        for (Layer layer : Layer.values()) {
            double x = 12 + layer.ordinal() % 2 * 186;
            double y = systems.size() * 82 + 32 + layer.ordinal() / 2 * 30;
            canvas.swatch(canvas.palette().band(layer), x, y - 13, 16, 16);
            canvas.text("body", x + 24, y, Anchor.START, messages.get("layer." + layer));
        }
    }

    /// One technology per back-end layer, so that the line fits a phone.
    private static String mainTechnologies(SoftwareSystem system) {
        return Arrays.stream(Layer.values())
                .filter(layer -> layer != Layer.FRONT_END)
                .map(system::technologies)
                .filter(technologies -> !technologies.isEmpty())
                .map(List::getFirst)
                .collect(joining(" · "));
    }

    private static String describe(List<SoftwareSystem> systems, Messages messages) {
        return systems.stream()
                .map(system -> "%s: %s (%s)."
                        .formatted(system.name(), messages.get("system." + system.id()), mainTechnologies(system)))
                .collect(joining(" "));
    }
}
