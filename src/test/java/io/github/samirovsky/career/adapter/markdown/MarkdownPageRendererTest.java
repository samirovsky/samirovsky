package io.github.samirovsky.career.adapter.markdown;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import io.github.samirovsky.career.adapter.yaml.YamlCareerRepository;
import io.github.samirovsky.career.application.Language;
import io.github.samirovsky.career.application.View;
import org.junit.jupiter.api.Test;

class MarkdownPageRendererTest {

    private final YamlCareerRepository repository = new YamlCareerRepository();
    private final MarkdownPageRenderer renderer = new MarkdownPageRenderer();

    @Test
    void the_current_view_and_language_are_marked_and_not_clickable() {
        String page = renderer.render(View.IMPACT, repository.messages(Language.FR));

        assertThat(page)
                .contains("<b>● Impact</b>", "<b>● Français</b>")
                .contains("href=\"../../views/fr/growth.md\"", "href=\"../../views/ar/impact.md\"")
                .doesNotContain("href=\"../../views/fr/impact.md\"");
    }

    @Test
    void arabic_pages_read_from_right_to_left() {
        assertThat(renderer.render(View.GROWTH, repository.messages(Language.AR)))
                .startsWith("<div dir=\"rtl\">");
    }

    @Test
    void a_readme_without_markers_is_rejected() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> renderer.refreshReadme("No markers", repository.messages(Language.EN)));
    }
}
