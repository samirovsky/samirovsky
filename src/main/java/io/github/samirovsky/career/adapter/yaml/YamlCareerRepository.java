package io.github.samirovsky.career.adapter.yaml;

import io.github.samirovsky.career.application.CareerRepository;
import io.github.samirovsky.career.application.Language;
import io.github.samirovsky.career.application.Messages;
import io.github.samirovsky.career.domain.Career;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Map;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectReader;
import tools.jackson.dataformat.yaml.YAMLMapper;

/// Reads the career and its wording from YAML files on the classpath.
public final class YamlCareerRepository implements CareerRepository {

    private static final YAMLMapper MAPPER = new YAMLMapper();

    @Override
    public Career career() {
        return read("/career.yaml", MAPPER.readerFor(Career.class));
    }

    @Override
    public Messages messages(Language language) {
        ObjectReader reader = MAPPER.readerFor(new TypeReference<Map<String, String>>() {});
        return new Messages(language, read("/messages/%s.yaml".formatted(language.code()), reader));
    }

    private static <T> T read(String resource, ObjectReader reader) {
        try (InputStream input = YamlCareerRepository.class.getResourceAsStream(resource)) {
            if (input == null) {
                throw new IllegalStateException("Missing resource " + resource);
            }
            return reader.readValue(input);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + resource, e);
        }
    }
}
