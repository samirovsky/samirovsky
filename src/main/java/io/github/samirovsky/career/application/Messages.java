package io.github.samirovsky.career.application;

import java.util.Map;
import java.util.Set;

/// The wording of the profile in one language.
public record Messages(Language language, Map<String, String> texts) {

    public Messages {
        texts = Map.copyOf(texts);
    }

    public String get(String key) {
        String text = texts.get(key);
        if (text == null) {
            throw new IllegalArgumentException("No %s message for '%s'".formatted(language, key));
        }
        return text;
    }

    public Set<String> keys() {
        return texts.keySet();
    }
}
