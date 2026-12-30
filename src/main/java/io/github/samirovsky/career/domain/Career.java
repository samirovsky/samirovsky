package io.github.samirovsky.career.domain;

import java.util.List;

/// Everything the profile tells, free of wording and drawing concerns.
public record Career(List<Chapter> chapters, List<SoftwareSystem> systems, List<Result> results, List<Task> workflow) {

    public Career {
        chapters = List.copyOf(chapters);
        systems = List.copyOf(systems);
        results = List.copyOf(results);
        workflow = List.copyOf(workflow);
    }

    public List<Step> steps() {
        return chapters.stream().flatMap(chapter -> chapter.steps().stream()).toList();
    }

    /// How many of the first `stepCount` steps built the skill.
    public int level(Skill skill, int stepCount) {
        return Math.toIntExact(steps().stream()
                .limit(stepCount)
                .filter(step -> step.builds().contains(skill))
                .count());
    }
}
