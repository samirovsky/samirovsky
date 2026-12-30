package io.github.samirovsky.career;

import io.github.samirovsky.career.adapter.file.DiskProfileFiles;
import io.github.samirovsky.career.adapter.markdown.MarkdownPageRenderer;
import io.github.samirovsky.career.adapter.svg.ArchitectureDiagram;
import io.github.samirovsky.career.adapter.svg.GrowthDiagram;
import io.github.samirovsky.career.adapter.svg.ImpactDiagram;
import io.github.samirovsky.career.adapter.svg.WorkflowDiagram;
import io.github.samirovsky.career.adapter.yaml.YamlCareerRepository;
import io.github.samirovsky.career.application.GenerateProfile;
import java.nio.file.Path;
import java.util.List;

/// Wires the application together and generates the profile in the current directory.
public final class Main {

    private Main() {}

    public static void main(String[] args) {
        new GenerateProfile(
                        new YamlCareerRepository(),
                        List.of(
                                new GrowthDiagram(),
                                new ArchitectureDiagram(),
                                new ImpactDiagram(),
                                new WorkflowDiagram()),
                        new MarkdownPageRenderer(),
                        new DiskProfileFiles(Path.of("")))
                .run();
        IO.println("Profile generated");
    }
}
