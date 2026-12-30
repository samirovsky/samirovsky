import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Draws the animated architecture on my GitHub profile.
 *
 * <p>Run it from the repository root: {@code java assets/Architecture.java}
 */
public class Architecture {

    record Node(String id, String title, String tech, int x, int y, int w, int h) {}
    record Edge(String id, String path) {}
    record Slab(String label, List<String> items, int y, int h, boolean arrows) {}
    record Panel(int x, int y, int charsPerLine) {}
    record Layout(String name, int width, int height, List<Node> nodes, List<Edge> edges,
                  List<Slab> slabs, Panel caption, String deliveryLink) {}

    /** A request (or its answer, when {@code back}) travelling along one edge. */
    record Hop(String edge, boolean back) {}
    record Step(String caption, List<Hop> hops, String node, boolean fails) {}

    record Theme(String name, String text, String muted, String line, String fill,
                 String accent, String failure) {}

    static final double SECONDS_PER_STEP = 2.2;

    static final List<Step> STORY = List.of(
        new Step("The gateway checks who is calling.", List.of(new Hop("in", false)), "gateway", false),
        new Step("The Java back-end applies the business rules.", List.of(new Hop("call", false)), "backend", false),
        new Step("Each change is recorded as an event.", List.of(new Hop("store", false)), "data", false),
        new Step("The orchestrator hands the task to its agents.", List.of(new Hop("plan", false)), "agents", false),
        new Step("Retrieval adds the right internal documents.",
            List.of(new Hop("search", false), new Hop("search", true)), "rag", false),
        new Step("The first model times out.", List.of(new Hop("primary", false)), "model", true),
        new Step("The fallback model takes over and answers.", List.of(new Hop("fallback", false)), "backup", false),
        new Step("The answer returns to the client.",
            List.of(new Hop("fallback", true), new Hop("plan", true), new Hop("call", true), new Hop("in", true)),
            "client", false));

    static final List<Theme> THEMES = List.of(
        new Theme("light", "#1f2328", "#59636e", "#aeb7c0", "#f6f8fa", "#b93815", "#cf222e"),
        new Theme("dark", "#f0f6fc", "#9198a1", "#4a525c", "#151b23", "#ff9a5c", "#ff7b72"));

    static final Layout WIDE = new Layout("wide", 882, 410,
        List.of(
            new Node("client", "Client", "Web · mobile", 1, 128, 104, 64),
            new Node("gateway", "API gateway", "APISIX · Keycloak", 141, 128, 142, 64),
            new Node("backend", "Java back-end", "Java 21 · Spring Boot", 319, 128, 172, 64),
            new Node("agents", "Agent orchestrator", "Spring AI · LangChain4j", 527, 128, 172, 64),
            new Node("model", "First model", "Called first", 735, 92, 146, 60),
            new Node("backup", "Fallback model", "Takes over", 735, 168, 146, 60),
            new Node("data", "Events and data", "Axon · PostgreSQL", 319, 268, 172, 64),
            new Node("rag", "Retrieval (RAG)", "Vector search", 527, 268, 172, 64)),
        List.of(
            new Edge("in", "M105 160H141"),
            new Edge("call", "M283 160H319"),
            new Edge("plan", "M491 160H527"),
            new Edge("store", "M405 192V268"),
            new Edge("search", "M613 192V268"),
            new Edge("primary", "M699 160H709Q717 160 717 152V130Q717 122 725 122H735"),
            new Edge("fallback", "M699 160H709Q717 160 717 168V190Q717 198 725 198H735")),
        List.of(
            new Slab("Delivery", List.of("OpenAPI 3.0 spec", "TDD and BDD", "GitHub Actions", "ArgoCD"), 1, 44, true),
            new Slab("Platform", List.of("Kubernetes · Helm", "Docker · Terraform", "AWS · Azure", "On-premise"), 365, 44, false)),
        new Panel(1, 284, 34), "M405 45V128");

    static final Layout NARROW = new Layout("narrow", 380, 584,
        List.of(
            new Node("client", "Client", "Web · mobile", 1, 86, 186, 56),
            new Node("gateway", "API gateway", "APISIX · Keycloak", 1, 172, 186, 56),
            new Node("backend", "Java back-end", "Java 21 · Spring Boot", 1, 258, 186, 56),
            new Node("agents", "Agent orchestrator", "Spring AI · LangChain4j", 1, 344, 186, 56),
            new Node("data", "Events and data", "Axon · PostgreSQL", 223, 258, 156, 56),
            new Node("rag", "Retrieval (RAG)", "Vector search", 223, 344, 156, 56),
            new Node("model", "First model", "Called first", 1, 432, 160, 56),
            new Node("backup", "Fallback model", "Takes over", 219, 432, 160, 56)),
        List.of(
            new Edge("in", "M94 142V172"),
            new Edge("call", "M94 228V258"),
            new Edge("plan", "M94 314V344"),
            new Edge("store", "M187 286H223"),
            new Edge("search", "M187 372H223"),
            new Edge("primary", "M70 400V432"),
            new Edge("fallback", "M150 400V408Q150 416 158 416H291Q299 416 299 424V432")),
        List.of(
            new Slab("Delivery", List.of("OpenAPI", "TDD, BDD", "CI", "ArgoCD"), 1, 62, true),
            new Slab("Platform", List.of("Kubernetes", "Terraform", "AWS", "Azure"), 521, 62, false)),
        new Panel(223, 104, 19), null);

    public static void main(String[] args) throws IOException {
        for (Layout layout : List.of(WIDE, NARROW)) {
            for (Theme theme : THEMES) {
                Path file = Path.of("assets", "architecture-%s-%s.svg".formatted(layout.name(), theme.name()));
                Files.writeString(file, draw(layout, theme));
                System.out.println("wrote " + file);
            }
        }
    }

    static String draw(Layout layout, Theme theme) {
        var css = new StringBuilder(baseCss(theme));
        var motion = new StringBuilder();
        var body = new StringBuilder();

        for (Slab slab : layout.slabs()) body.append(slab(slab, layout.width()));
        if (layout.deliveryLink() != null) {
            body.append("<path class='edge dashed' d='%s' marker-end='url(#arrow)'/>\n".formatted(layout.deliveryLink()));
        }
        for (Edge edge : layout.edges()) {
            body.append("<path class='edge' d='%s' marker-end='url(#arrow)'/>\n".formatted(edge.path()));
        }
        for (Node node : layout.nodes()) body.append(node(node));
        body.append(caption(layout.caption(), "still", "One request, end to end", "From the gateway to the model, and back."));

        double share = 100.0 / STORY.size();
        for (int i = 0; i < STORY.size(); i++) {
            Step step = STORY.get(i);
            double start = i * share;
            double end = start + share;
            double hopShare = share * (step.hops().size() > 2 ? 0.7 : 0.4) / step.hops().size();

            for (int h = 0; h < step.hops().size(); h++) {
                Hop hop = step.hops().get(h);
                String id = "h" + i + h;
                double from = start + h * hopShare;
                Edge edge = layout.edges().stream().filter(e -> e.id().equals(hop.edge())).findFirst().orElseThrow();
                body.append("<path id='%s' class='hop' pathLength='100' d='%s'/>\n".formatted(id, edge.path()));
                motion.append(travel(id, from, from + hopShare, hop.back()));
            }

            Node node = layout.nodes().stream().filter(n -> n.id().equals(step.node())).findFirst().orElseThrow();
            boolean roundTrip = step.hops().size() == 2;
            double arrival = start + hopShare * (roundTrip ? 1 : step.hops().size());
            body.append("<rect id='n%d' class='glow%s' x='%d' y='%d' width='%d' height='%d' rx='8'/>\n".formatted(
                i, step.fails() ? " failed" : "", node.x(), node.y(), node.w(), node.h()));
            motion.append(show("n" + i, arrival, end));

            body.append(caption(layout.caption(), "s" + i, "Step %d of %d".formatted(i + 1, STORY.size()), step.caption()));
            motion.append(show("s" + i, start, end));
        }
        css.append("@media (prefers-reduced-motion:no-preference){#still{display:none}\n").append(motion).append("}\n");

        return """
            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 %1$d %2$d" width="%1$d" height="%2$d" role="img" aria-labelledby="t d">
            <title id="t">An architecture built from my skills</title>
            <desc id="d">A request passes an API gateway, a Java back-end and an agent orchestrator. Retrieval adds context, the first model times out, a fallback model answers, and the answer returns to the client.</desc>
            <defs><marker id="arrow" viewBox="0 0 8 8" refX="7" refY="4" markerWidth="7" markerHeight="7" orient="auto"><path d="M0 0L8 4L0 8Z" fill="%3$s"/></marker></defs>
            <style>
            %4$s</style>
            %5$s</svg>
            """.formatted(layout.width(), layout.height(), theme.line(), css, body).replace('\'', '"');
    }

    static String baseCss(Theme t) {
        return """
            text{font-family:-apple-system,BlinkMacSystemFont,"Segoe UI","Noto Sans",Helvetica,Arial,sans-serif;font-size:12px;fill:%2$s}
            .title{font-size:14px;font-weight:600;fill:%1$s}
            .box{fill:%4$s;stroke:%3$s}
            .edge{fill:none;stroke:%3$s;stroke-width:1.5}
            .dashed{stroke-dasharray:4 4}
            .step{font-weight:600;fill:%5$s}
            .story{font-size:15px;fill:%1$s}
            .hop{fill:none;stroke:%5$s;stroke-width:4;stroke-linecap:round;stroke-dasharray:30 300;opacity:0}
            .glow{fill:%5$s;fill-opacity:.1;stroke:%5$s;stroke-width:2;opacity:0}
            .failed{fill:%6$s;stroke:%6$s;stroke-dasharray:5 4}
            .caption{opacity:0}
            #still{opacity:1}
            """.formatted(t.text(), t.muted(), t.line(), t.fill(), t.accent(), t.failure()).replace("\"", "'");
    }

    static String node(Node n) {
        int middle = n.y() + n.h() / 2;
        return """
            <rect class='box' x='%1$d' y='%2$d' width='%3$d' height='%4$d' rx='8'/>
            <text class='title' x='%5$d' y='%6$d' text-anchor='middle'>%8$s</text>
            <text x='%5$d' y='%7$d' text-anchor='middle'>%9$s</text>
            """.formatted(n.x(), n.y(), n.w(), n.h(), n.x() + n.w() / 2, middle - 4, middle + 15, n.title(), n.tech());
    }

    static String slab(Slab s, int width) {
        boolean stacked = s.h() > 50;
        int labelWidth = stacked ? 0 : 104;
        int baseline = stacked ? s.y() + 47 : s.y() + 27;
        double column = (width - 2.0 - labelWidth) / s.items().size();
        var out = new StringBuilder("<rect class='box' x='1' y='%d' width='%d' height='%d' rx='8'/>\n".formatted(s.y(), width - 2, s.h()));
        out.append(stacked
            ? "<text class='title' x='%d' y='%d' text-anchor='middle'>%s</text>\n".formatted(width / 2, s.y() + 24, s.label())
            : "<text class='title' x='18' y='%d'>%s</text>\n".formatted(baseline, s.label()));
        for (int i = 0; i < s.items().size(); i++) {
            double center = 1 + labelWidth + column * (i + 0.5);
            out.append(fmt("<text x='%.1f' y='%d' text-anchor='middle'>%s</text>\n", center, baseline, s.items().get(i)));
            if (s.arrows() && i > 0) {
                double x = 1 + labelWidth + column * i;
                out.append(fmt("<path class='edge' d='M%.1f %dh14' marker-end='url(#arrow)'/>\n", x - 7, baseline - 4));
            }
        }
        return out.toString();
    }

    static String caption(Panel p, String id, String heading, String sentence) {
        var out = new StringBuilder("<g id='%s' class='caption'><text class='step' x='%d' y='%d'>%s</text>".formatted(id, p.x(), p.y(), heading));
        int y = p.y() + 24;
        for (String line : wrap(sentence, p.charsPerLine())) {
            out.append("<text class='story' x='%d' y='%d'>%s</text>".formatted(p.x(), y, line));
            y += 21;
        }
        return out.append("</g>\n").toString();
    }

    static List<String> wrap(String sentence, int limit) {
        var lines = new ArrayList<String>();
        var line = new StringBuilder();
        for (String word : sentence.split(" ")) {
            if (!line.isEmpty() && line.length() + 1 + word.length() > limit) {
                lines.add(line.toString());
                line.setLength(0);
            }
            if (!line.isEmpty()) line.append(' ');
            line.append(word);
        }
        lines.add(line.toString());
        return lines;
    }

    /** Slides a 30-unit dash along a path normalised to 100 units. */
    static String travel(String id, double from, double to, boolean back) {
        int first = back ? -100 : 30;
        int last = back ? 30 : -100;
        return fmt("@keyframes %1$s{0%%,%2$.2f%%{opacity:0;stroke-dashoffset:%4$d}%5$.2f%%{opacity:1;stroke-dashoffset:%4$d}%3$.2f%%{opacity:1;stroke-dashoffset:%6$d}%7$.2f%%,100%%{opacity:0;stroke-dashoffset:%6$d}}\n",
            id, from, to, first, from + 0.01, last, to + 0.01) + play(id, "linear");
    }

    static String show(String id, double from, double to) {
        double fade = 0.8;
        String before = from < 0.01 ? "0%{opacity:0}" : fmt("0%%,%.2f%%{opacity:0}", from);
        String after = to > 99.99 ? "100%{opacity:0}" : fmt("%.2f%%,100%%{opacity:0}", to);
        return fmt("@keyframes %s{%s%.2f%%,%.2f%%{opacity:1}%s}\n", id, before, from + fade, to - fade, after) + play(id, "ease-out");
    }

    static String play(String id, String easing) {
        return fmt("#%1$s{animation:%1$s %2$.1fs %3$s infinite}\n", id, STORY.size() * SECONDS_PER_STEP, easing);
    }

    static String fmt(String pattern, Object... args) {
        return String.format(Locale.ROOT, pattern, args);
    }
}
