package io.github.samirovsky.career.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CareerTest {

    private static final Career CAREER = new Career(
            List.of(
                    new Chapter("learn", List.of(new Step("school", "School", Set.of(Skill.SCIENCE)))),
                    new Chapter("lead", List.of(new Step("lead", "Lead", Set.of(Skill.SCIENCE, Skill.LEADERSHIP))))),
            List.of(),
            List.of(),
            List.of());

    @Test
    void steps_follow_the_order_of_the_chapters() {
        assertThat(CAREER.steps()).extracting(Step::id).containsExactly("school", "lead");
    }

    @Test
    void a_skill_grows_with_each_step_that_builds_it() {
        assertThat(CAREER.level(Skill.SCIENCE, 0)).isZero();
        assertThat(CAREER.level(Skill.SCIENCE, 1)).isEqualTo(1);
        assertThat(CAREER.level(Skill.SCIENCE, 2)).isEqualTo(2);
        assertThat(CAREER.level(Skill.LEADERSHIP, 1)).isZero();
    }

    @Test
    void a_result_cannot_highlight_more_than_its_total() {
        assertThatIllegalArgumentException().isThrownBy(() -> new Result("id", "name", "11/10", 11, 10, 0));
    }
}
