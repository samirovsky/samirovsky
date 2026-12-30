package io.github.samirovsky.career.application;

import io.github.samirovsky.career.domain.Career;
import java.util.List;

/// Generates every diagram and page of the profile.
public final class GenerateProfile {

    private final CareerRepository repository;
    private final List<DiagramRenderer> diagrams;
    private final PageRenderer pages;
    private final ProfileFiles files;

    public GenerateProfile(
            CareerRepository repository, List<DiagramRenderer> diagrams, PageRenderer pages, ProfileFiles files) {
        this.repository = repository;
        this.diagrams = List.copyOf(diagrams);
        this.pages = pages;
        this.files = files;
    }

    public void run() {
        Career career = repository.career();
        for (Language language : Language.values()) {
            Messages messages = repository.messages(language);
            diagrams.forEach(diagram -> publish(diagram, career, messages));
        }
        String readme = files.read(ProfilePaths.README);
        files.write(ProfilePaths.README, pages.refreshReadme(readme, repository.messages(Language.EN)));
    }

    private void publish(DiagramRenderer diagram, Career career, Messages messages) {
        for (Format format : Format.values()) {
            for (Theme theme : Theme.values()) {
                String path = ProfilePaths.diagram(diagram.view(), messages.language(), format, theme);
                files.write(path, diagram.render(new DiagramRequest(career, messages, format, theme)));
            }
        }
        files.write(ProfilePaths.page(diagram.view(), messages.language()), pages.render(diagram.view(), messages));
    }
}
