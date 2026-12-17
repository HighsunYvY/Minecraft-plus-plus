package dev.mcplusplus.core;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** One ordered list per entrypoint. A failed startup must not register callbacks twice. */
public final class Features {
    private final Map<String, Runnable> entries = new LinkedHashMap<>();
    private boolean started;

    public void add(String id, Runnable initializer) {
        if (started) {
            throw new IllegalStateException("Feature list already started");
        }
        if (!id.matches("[a-z][a-z0-9_]*")) {
            throw new IllegalArgumentException("Invalid feature id: " + id);
        }
        if (entries.putIfAbsent(id, Objects.requireNonNull(initializer)) != null) {
            throw new IllegalArgumentException("Duplicate feature: " + id);
        }
    }

    public List<String> ids() {
        return List.copyOf(entries.keySet());
    }

    public void initialize() {
        if (started) {
            throw new IllegalStateException("Feature list already started");
        }
        started = true;
        entries.forEach((id, initializer) -> {
            try {
                initializer.run();
            } catch (RuntimeException cause) {
                throw new IllegalStateException("Failed to initialize feature: " + id, cause);
            }
        });
    }
}
