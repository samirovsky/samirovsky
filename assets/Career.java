import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * My career as growing skills: every step widens the bands of the skills it built.
 *
 * <p>Run it from the repository root: {@code java assets/Career.java}
 */
public class Career {

    enum Skill {
        SCIENCE("Science", "#c9d3dc", "#2f3b48"),
        ENGINEERING("Engineering", "#a3b8c9", "#40586c"),
        QUALITY("Quality", "#7898ae", "#577890"),
        ARCHITECTURE("Architecture", "#4b7590", "#7a9db5"),
        LEADERSHIP("Leadership", "#e39b78", "#c2693f"),
        AI("AI engineering", "#b93815", "#ff9a5c");

        final String label;
        final String light;
        final String dark;

        Skill(String label, String light, String dark) {
            this.label = label;
            this.light = light;
            this.dark = dark;
        }
    }

    record Step(String years, String place, String role, String achieved, String gained, List<Skill> builds) {}
    record Chapter(String title, int first, int last) {}
    record Theme(String name, String page, String text, String muted, String line, String accent) {}
    record Point(double x, double y) {}

    static final List<Step> STEPS = List.of(
        new Step("2009–2014", "INSAT", "Engineering student", "Led the student AI team", "Algorithms, AI",
            List.of(Skill.SCIENCE)),
        new Step("2014", "Télécom SudParis", "Computer vision intern", "Indoor navigation with visual SLAM", "Computer vision, C++",
            List.of(Skill.SCIENCE)),
        new Step("2014–2015", "TELNET", "Java engineer", "Interbank payment and clearing", "Java EE, payments",
            List.of(Skill.ENGINEERING)),
        new Step("2015–2017", "SunGard – FIS", "Java and C++ engineer", "Bravo Award for pre-trade risk", "Critical systems",
            List.of(Skill.ENGINEERING)),
        new Step("2017", "ViaMichelin", "Back-end engineer", "Vector map back-end", "Docker, code analysis",
            List.of(Skill.ENGINEERING, Skill.QUALITY)),
        new Step("2017–2018", "BRED", "Senior engineer and coach", "Fraud detection with ML", "Applied ML, coaching",
            List.of(Skill.ENGINEERING, Skill.LEADERSHIP, Skill.AI)),
        new Step("2019–2021", "ADP", "Tech lead", "Team about 5× more productive", "Leading, release, QA",
            List.of(Skill.QUALITY, Skill.LEADERSHIP)),
        new Step("2020", "EFREI Paris", "Professor", "Taught advanced Java", "Teaching",
            List.of(Skill.LEADERSHIP)),
        new Step("2021", "Finastra", "Tech lead", "OpenAPI-first build plugin", "CQRS, API-first",
            List.of(Skill.QUALITY, Skill.ARCHITECTURE)),
        new Step("2021–2023", "GRTgaz", "Technical lead", "AWS migration plan for ~20 apps", "Cloud architecture",
            List.of(Skill.ARCHITECTURE, Skill.LEADERSHIP)),
        new Step("2023–2025", "TotalEnergies", "Technical lead", "AI to cut offshore emissions", "Data and UX squad",
            List.of(Skill.QUALITY, Skill.ARCHITECTURE, Skill.LEADERSHIP, Skill.AI)),
        new Step("2025", "GovStack", "Senior engineer", "E-signature for Djibouti", "Cryptography",
            List.of(Skill.ENGINEERING)),
        new Step("2025", "Tinubu", "Interim tech lead", "Insurance platform from scratch", "Claude Code in a squad",
            List.of(Skill.ARCHITECTURE, Skill.LEADERSHIP, Skill.AI)),
        new Step("Today", "Mistral AI", "Senior software and AI engineer", "Multi-agent system in Java", "Agents, RAG, on-premise AI",
            List.of(Skill.ARCHITECTURE, Skill.AI)));

    static final List<Chapter> CHAPTERS = List.of(
        new Chapter("Learn", 0, 1), new Chapter("Build", 2, 5),
        new Chapter("Lead", 6, 11), new Chapter("Lead with AI", 12, 13));

    static final List<Theme> THEMES = List.of(
        new Theme("light", "#ffffff", "#1f2328", "#59636e", "#aeb7c0", "#b93815"),
        new Theme("dark", "#0d1117", "#f0f6fc", "#9198a1", "#4a525c", "#ff9a5c"));

    static final double SECONDS_PER_STEP = 2.4;
    static final double SECONDS_AT_END = 4;
    static final double DURATION = STEPS.size() * SECONDS_PER_STEP + SECONDS_AT_END;

    /** Where the chart sits. The wide one grows upwards over time; the narrow one grows rightwards, going down. */
    record Chart(boolean wide, int width, int height, double start, double first, double spacing, double end,
                 double base, double unit) {

        double time(int step) {
            return step < 0 ? start : first + step * spacing;
        }

        Point at(double time, double level) {
            return wide ? new Point(time, base - level * unit) : new Point(base + level * unit, time);
        }
    }

    static final Chart WIDE = new Chart(true, 882, 420, 4, 46, 48.5, 712, 346, 10);
    static final Chart NARROW = new Chart(false, 380, 756, 118, 144, 36, 640, 118, 9.6);

    public static void main(String[] args) throws IOException {
        for (Theme theme : THEMES) {
            write("wide", theme, draw(WIDE, theme));
            write("narrow", theme, draw(NARROW, theme));
        }
    }

    static void write(String layout, Theme theme, String svg) throws IOException {
        Path file = Path.of("assets", "career-%s-%s.svg".formatted(layout, theme.name()));
        Files.writeString(file, svg);
        System.out.println("wrote " + file);
    }

    static String draw(Chart chart, Theme theme) {
        var body = new StringBuilder();
        var motion = new StringBuilder();

        for (Skill skill : Skill.values()) {
            body.append("<path fill=\"%s\" class=\"band\" d=\"%s\"/>\n".formatted(
                theme.name().equals("dark") ? skill.dark : skill.light, band(chart, skill)));
        }
        body.append(veil(chart)).append(labels(chart, theme)).append(chapters(chart));

        for (int i = 0; i < STEPS.size(); i++) {
            Point node = chart.at(chart.time(i), total(i));
            Point foot = chart.at(chart.time(i), 0);
            body.append(fmt("<circle class=\"node\" cx=\"%.1f\" cy=\"%.1f\" r=\"4\"/>\n", node.x(), node.y()));
            if (chart.wide()) {
                int drop = i % 2 == 0 ? 20 : 38;
                body.append(fmt("<path class=\"tick\" d=\"M%.1f %.1fv%d\"/>", foot.x(), foot.y() + 3, drop - 14));
                body.append(fmt("<text id=\"p%d\" class=\"place\" x=\"%.1f\" y=\"%.1f\" text-anchor=\"middle\">%s</text>\n",
                    i, foot.x(), foot.y() + drop, STEPS.get(i).place()));
            } else {
                body.append(fmt("<text id=\"p%d\" class=\"place\" x=\"%.1f\" y=\"%.1f\" text-anchor=\"end\">%s</text>\n",
                    i, foot.x() - 8, foot.y() + 4, STEPS.get(i).place()));
            }
            double from = i * SECONDS_PER_STEP;
            double to = from + SECONDS_PER_STEP;
            motion.append(recolour("p" + i, from, to, theme));
            body.append(caption(chart, "c" + i, STEPS.get(i).place(), STEPS.get(i).role() + ", " + STEPS.get(i).years(),
                STEPS.get(i).achieved(), "+ " + STEPS.get(i).gained()));
            motion.append(show("c" + i, from, to));
        }
        double finish = STEPS.size() * SECONDS_PER_STEP;
        body.append(caption(chart, "result", "Technical lead,", null, "augmented by AI", null));
        motion.append(show("result", finish, DURATION));

        Point end = chart.at(chart.end(), total(STEPS.size() - 1));
        body.append(fmt("<g id=\"px\" style=\"transform:translateX(%.1fpx)\"><g id=\"py\" style=\"transform:translateY(%.1fpx)\"><circle class=\"head\" r=\"8\"/></g></g>\n", end.x(), end.y()));
        motion.append(playhead(chart));
        return svg(chart, theme, body, motion);
    }

    /** How many steps up to and including this one built the skill. */
    static int level(Skill skill, int step) {
        return (int) STEPS.stream().limit(step + 1).filter(s -> s.builds().contains(skill)).count();
    }

    static int below(Skill skill, int step) {
        int sum = 0;
        for (Skill s : Skill.values()) if (s.ordinal() < skill.ordinal()) sum += level(s, step);
        return sum;
    }

    static int total(int step) {
        return STEPS.stream().limit(step + 1).mapToInt(s -> s.builds().size()).sum();
    }

    static String band(Chart chart, Skill skill) {
        int last = STEPS.size() - 1;
        var path = new StringBuilder("M").append(xy(chart.at(chart.start(), 0)));
        for (int i = 0; i <= last; i++) path.append(curve(chart, i - 1, below(skill, i - 1), i, below(skill, i)));
        path.append("L").append(xy(chart.at(chart.end(), below(skill, last))));
        path.append("L").append(xy(chart.at(chart.end(), below(skill, last) + level(skill, last))));
        path.append("L").append(xy(chart.at(chart.time(last), below(skill, last) + level(skill, last))));
        for (int i = last; i >= 0; i--) {
            path.append(curve(chart, i, below(skill, i) + level(skill, i), i - 1, below(skill, i - 1) + level(skill, i - 1)));
        }
        return path.append("Z").toString();
    }

    static String curve(Chart chart, int from, int levelFrom, int to, int levelTo) {
        double middle = (chart.time(from) + chart.time(to)) / 2;
        return "C%s %s %s".formatted(xy(chart.at(middle, levelFrom)), xy(chart.at(middle, levelTo)), xy(chart.at(chart.time(to), levelTo)));
    }

    /** Fades the part of the chart that has not been replayed yet. */
    static String veil(Chart chart) {
        double length = chart.end() - chart.start();
        double depth = (total(STEPS.size() - 1) + 2) * chart.unit();
        return chart.wide()
            ? fmt("<rect id=\"veil\" x=\"%.1f\" y=\"%.1f\" width=\"%.1f\" height=\"%.1f\"/>\n", chart.start(), chart.base() - depth, length + 1, depth)
            : fmt("<rect id=\"veil\" x=\"%.1f\" y=\"%.1f\" width=\"%.1f\" height=\"%.1f\"/>\n", chart.base(), chart.start(), depth, length + 1);
    }

    static String labels(Chart chart, Theme theme) {
        var out = new StringBuilder();
        int last = STEPS.size() - 1;
        for (Skill skill : Skill.values()) {
            if (chart.wide()) {
                Point p = chart.at(chart.end(), below(skill, last) + level(skill, last) / 2.0);
                out.append(fmt("<text class=\"skill\" x=\"%.1f\" y=\"%.1f\">%s</text>\n", p.x() + 14, p.y() + 5, skill.label));
            } else {
                int column = skill.ordinal() % 2, row = skill.ordinal() / 2;
                double x = 16 + column * 186, y = chart.end() + 40 + row * 30;
                out.append(fmt("<rect x=\"%.1f\" y=\"%.1f\" width=\"16\" height=\"16\" rx=\"4\" fill=\"%s\"/>", x, y - 13,
                    theme.name().equals("dark") ? skill.dark : skill.light));
                out.append(fmt("<text class=\"skill\" x=\"%.1f\" y=\"%.1f\">%s</text>\n", x + 26, y, skill.label));
            }
        }
        return out.toString();
    }

    static String chapters(Chart chart) {
        if (!chart.wide()) return "";
        var out = new StringBuilder();
        for (Chapter c : CHAPTERS) {
            double from = chart.time(c.first()) - chart.spacing() / 2 + 4;
            double to = chart.time(c.last()) + chart.spacing() / 2 - 4;
            out.append(fmt("<path class=\"span\" d=\"M%.1f %.1fH%.1f\"/>", from, chart.base() + 50, to));
            out.append(fmt("<text class=\"chapter\" x=\"%.1f\" y=\"%.1f\" text-anchor=\"middle\">%s</text>\n", (from + to) / 2, chart.base() + 69, c.title()));
        }
        return out.toString();
    }

    static String caption(Chart chart, String id, String title, String role, String achieved, String gained) {
        var out = new StringBuilder("<g id=\"%s\" class=\"caption\">".formatted(id));
        out.append("<text class=\"big\" x=\"4\" y=\"28\">%s</text>".formatted(title));
        if (role == null) {
            out.append("<text class=\"big accent\" x=\"4\" y=\"60\">%s</text>".formatted(achieved));
        } else {
            out.append("<text class=\"role\" x=\"4\" y=\"49\">%s</text>".formatted(role));
            out.append("<text class=\"did\" x=\"4\" y=\"75\">%s</text>".formatted(achieved));
            out.append("<text class=\"gain accent\" x=\"4\" y=\"97\">%s</text>".formatted(gained));
        }
        return out.append("</g>\n").toString();
    }

    static String playhead(Chart chart) {
        var x = new StringBuilder();
        var y = new StringBuilder();
        var veil = new StringBuilder();
        double length = chart.end() - chart.start();
        for (int i = -1; i <= STEPS.size(); i++) {
            boolean finish = i == STEPS.size();
            double time = finish ? chart.end() : chart.time(i);
            Point p = chart.at(time, finish ? total(i - 1) : i < 0 ? 0 : total(i));
            double arrive = i < 0 ? 0 : i * SECONDS_PER_STEP + 0.9;
            double leave = i < 0 ? 0 : finish ? DURATION : (i + 1) * SECONDS_PER_STEP;
            String at = i < 0 ? "0%" : fmt("%.2f%%,%.2f%%", percent(arrive), percent(leave));
            x.append(fmt("%s{transform:translateX(%.1fpx)}", at, p.x()));
            y.append(fmt("%s{transform:translateY(%.1fpx)}", at, p.y()));
            veil.append(fmt("%s{transform:scale%s(%.4f)}", at, chart.wide() ? "X" : "Y", (chart.end() - time) / length));
        }
        String along = "linear", across = "cubic-bezier(.5,0,.5,1)";
        String origin = chart.wide() ? fmt("%.1fpx 0", chart.end() + 1) : fmt("0 %.1fpx", chart.end() + 1);
        return "@keyframes px{%s}\n@keyframes py{%s}\n@keyframes veil{%s}\n".formatted(x, y, veil)
            + play("px", chart.wide() ? along : across) + play("py", chart.wide() ? across : along)
            + "#veil{opacity:.8;transform-origin:%s}\n".formatted(origin) + play("veil", along);
    }

    static String show(String id, double from, double to) {
        String before = from < 0.01 ? "0%{opacity:0}" : fmt("0%%,%.2f%%{opacity:0}", percent(from));
        String after = to > DURATION - 0.01 ? "100%{opacity:0}" : fmt("%.2f%%,100%%{opacity:0}", percent(to));
        return fmt("@keyframes %s{%s%.2f%%,%.2f%%{opacity:1}%s}\n", id, before, percent(from + 0.25), percent(to - 0.15), after) + play(id, "linear");
    }

    static String recolour(String id, double from, double to, Theme t) {
        String rest = "{fill:%s}".formatted(t.muted());
        String before = from < 0.01 ? "0%" + rest : fmt("0%%,%.2f%%", percent(from)) + rest;
        return "@keyframes %s{%s%s{fill:%s}%s%s}\n".formatted(id, before, fmt("%.2f%%,%.2f%%", percent(from + 0.3), percent(to - 0.1)),
            t.accent(), fmt("%.2f%%,100%%", percent(to)), rest) + play(id, "linear");
    }

    static String play(String id, String easing) {
        return fmt("#%1$s{animation:%1$s %2$.1fs %3$s infinite}\n", id, DURATION, easing);
    }

    static double percent(double seconds) {
        return 100 * seconds / DURATION;
    }

    static String svg(Chart chart, Theme t, StringBuilder body, StringBuilder motion) {
        String css = """
            text{font-family:-apple-system,BlinkMacSystemFont,'Segoe UI','Noto Sans',Helvetica,Arial,sans-serif;font-size:12px;fill:%2$s}
            .band{stroke:%4$s;stroke-width:1.5}
            #veil{fill:%4$s;opacity:0}
            .node{fill:%4$s;stroke:%1$s;stroke-width:2}
            .head{fill:%5$s;stroke:%4$s;stroke-width:3}
            .tick{stroke:%3$s}
            .span{stroke:%3$s;stroke-width:3;stroke-linecap:round}
            .skill{font-size:14px;font-weight:600;fill:%1$s}
            .chapter{font-size:14px;font-weight:600;fill:%1$s}
            .big{font-size:26px;font-weight:700;fill:%1$s}
            .role{font-size:14px}
            .did{font-size:18px;fill:%1$s}
            .gain{font-size:14px;font-weight:600}
            .accent{fill:%5$s}
            .caption{opacity:0}
            #result{opacity:1}
            """.formatted(t.text(), t.muted(), t.line(), t.page(), t.accent());
        return """
            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 %1$d %2$d" width="%1$d" height="%2$d" role="img" aria-labelledby="t d">
            <title id="t">My career as growing skills</title>
            <desc id="d">%3$s</desc>
            <style>
            %4$s@media (prefers-reduced-motion:no-preference){
            %5$s}
            </style>
            %6$s</svg>
            """.formatted(chart.width(), chart.height(), description(), css, motion, body);
    }

    static String description() {
        var sentences = new ArrayList<String>();
        for (Step s : STEPS) {
            sentences.add("%s, %s, %s: %s. Gained: %s.".formatted(s.years(), s.place(), s.role(), s.achieved(), s.gained()));
        }
        return String.join(" ", sentences);
    }

    static String xy(Point p) {
        return fmt("%.1f %.1f", p.x(), p.y());
    }

    static String fmt(String pattern, Object... args) {
        return String.format(Locale.ROOT, pattern, args);
    }
}
