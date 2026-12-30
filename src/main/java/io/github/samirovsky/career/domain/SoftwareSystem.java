package io.github.samirovsky.career.domain;

import java.util.List;
import java.util.Map;

/// A system I worked on, with the technologies I used in each layer.
public record SoftwareSystem(String id, String name, Map<Layer, List<String>> stack) {

    public SoftwareSystem {
        stack = Map.copyOf(stack);
    }

    public List<String> technologies(Layer layer) {
        return stack.getOrDefault(layer, List.of());
    }
}
