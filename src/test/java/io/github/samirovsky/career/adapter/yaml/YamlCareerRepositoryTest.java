package io.github.samirovsky.career.adapter.yaml;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import io.github.samirovsky.career.application.Language;
import io.github.samirovsky.career.application.Messages;
import io.github.samirovsky.career.domain.Step;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class YamlCareerRepositoryTest {

    private final YamlCareerRepository repository = new YamlCareerRepository();

    @Test
    void the_career_runs_from_insat_to_mistral() {
        assertThat(repository.career().steps())
                .extracting(Step::name)
                .hasSize(14)
                .startsWith("INSAT", "Télécom SudParis")
                .endsWith("Tinubu", "Mistral AI");
    }

    @ParameterizedTest
    @EnumSource
    void every_language_has_the_same_messages(Language language) {
        Messages english = repository.messages(Language.EN);
        Messages translated = repository.messages(language);

        assertThat(translated.keys()).containsExactlyInAnyOrderElementsOf(english.keys());
        assertThat(translated.texts().values()).noneMatch(String::isBlank);
    }

    @Test
    void a_missing_message_is_reported_with_its_key() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> repository.messages(Language.FR).get("unknown.key"))
                .withMessageContaining("FR")
                .withMessageContaining("unknown.key");
    }
}
