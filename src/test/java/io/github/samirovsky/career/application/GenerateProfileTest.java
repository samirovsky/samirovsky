package io.github.samirovsky.career.application;

import static java.util.stream.Collectors.toMap;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import io.github.samirovsky.career.adapter.markdown.MarkdownPageRenderer;
import io.github.samirovsky.career.adapter.svg.ArchitectureDiagram;
import io.github.samirovsky.career.adapter.svg.GrowthDiagram;
import io.github.samirovsky.career.adapter.svg.ImpactDiagram;
import io.github.samirovsky.career.adapter.svg.WorkflowDiagram;
import io.github.samirovsky.career.adapter.yaml.YamlCareerRepository;
import java.io.StringReader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.xml.sax.InputSource;

class GenerateProfileTest {

    private static final Pattern RELATIVE_LINK = Pattern.compile("(?:href|src|srcset)=\"([^\"]+)\"");
    private static final InMemoryFiles FILES = new InMemoryFiles();

    @BeforeAll
    static void generate() {
        FILES.write(ProfilePaths.README, "Intro\n<!-- career:start -->old<!-- career:end -->\nOutro");
        new GenerateProfile(
                        new YamlCareerRepository(),
                        List.of(
                                new GrowthDiagram(),
                                new ArchitectureDiagram(),
                                new ImpactDiagram(),
                                new WorkflowDiagram()),
                        new MarkdownPageRenderer(),
                        FILES)
                .run();
    }

    @Test
    void every_view_exists_in_every_language_format_and_theme() {
        for (View view : View.values()) {
            for (Language language : Language.values()) {
                assertThat(FILES.contents).containsKey(ProfilePaths.page(view, language));
                for (Format format : Format.values()) {
                    for (Theme theme : Theme.values()) {
                        assertThat(FILES.contents).containsKey(ProfilePaths.diagram(view, language, format, theme));
                    }
                }
            }
        }
    }

    @Test
    void every_diagram_is_well_formed_and_readable_without_animation() throws ParserConfigurationException {
        var parser = DocumentBuilderFactory.newInstance().newDocumentBuilder();
        assertThat(filesEndingWith(".svg")).allSatisfy((_, svg) -> {
            assertThatCode(() -> parser.parse(new InputSource(new StringReader(svg))))
                    .doesNotThrowAnyException();
            assertThat(svg).contains("prefers-reduced-motion:no-preference", "<title", "<desc");
        });
    }

    @Test
    void figures_keep_their_order_in_right_to_left_languages() {
        String impact = FILES.read(ProfilePaths.diagram(View.IMPACT, Language.AR, Format.WIDE, Theme.LIGHT));

        assertThat(impact).contains("\u2066&gt;90%\u2069");
    }

    @Test
    void every_button_and_image_leads_to_a_generated_file() {
        assertThat(filesEndingWith(".md")).allSatisfy((path, page) -> {
            String base = path.equals(ProfilePaths.README) ? "" : "../../";
            List<String> targets = RELATIVE_LINK
                    .matcher(page)
                    .results()
                    .map(match -> match.group(1))
                    .toList();
            assertThat(targets).hasSize(10).allSatisfy(target -> {
                assertThat(target).startsWith(base);
                assertThat(FILES.contents).containsKey(target.substring(base.length()));
            });
        });
    }

    @Test
    void the_hand_written_part_of_the_readme_is_kept() {
        assertThat(FILES.read(ProfilePaths.README))
                .startsWith("Intro\n")
                .endsWith("\nOutro")
                .doesNotContain("old");
    }

    private static Map<String, String> filesEndingWith(String extension) {
        return FILES.contents.entrySet().stream()
                .filter(file -> file.getKey().endsWith(extension))
                .collect(toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    private static final class InMemoryFiles implements ProfileFiles {

        private final Map<String, String> contents = new HashMap<>();

        @Override
        public String read(String path) {
            return contents.get(path);
        }

        @Override
        public void write(String path, String content) {
            contents.put(path, content);
        }
    }
}
