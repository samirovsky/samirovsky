package io.github.samirovsky.career;

import static com.tngtech.archunit.base.DescribedPredicate.alwaysTrue;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.type;
import static com.tngtech.archunit.library.Architectures.onionArchitecture;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

class ArchitectureTest {

    private static final String ROOT = "io.github.samirovsky.career";
    private static final JavaClasses CLASSES = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .importPackages(ROOT);

    @Test
    void dependencies_point_towards_the_domain() {
        onionArchitecture()
                .domainModels(ROOT + ".domain..")
                .domainServices(ROOT + ".domain..")
                .applicationServices(ROOT + ".application..")
                .adapter("yaml", ROOT + ".adapter.yaml..")
                .adapter("svg", ROOT + ".adapter.svg..")
                .adapter("markdown", ROOT + ".adapter.markdown..")
                .adapter("file", ROOT + ".adapter.file..")
                .ignoreDependency(type(Main.class), alwaysTrue())
                .check(CLASSES);
    }

    @Test
    void packages_have_no_cycles() {
        slices().matching(ROOT + ".(**)").should().beFreeOfCycles().check(CLASSES);
    }
}
