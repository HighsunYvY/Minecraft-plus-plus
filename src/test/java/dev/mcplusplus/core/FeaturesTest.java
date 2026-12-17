package dev.mcplusplus.core;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FeaturesTest {
    @Test void emptyProjectCanStart() {
        var features = new Features();
        features.initialize();
        assertTrue(features.ids().isEmpty());
    }

    @Test void initializesOnceInDeclarationOrder() {
        var features = new Features();
        var events = new ArrayList<String>();
        features.add("z", () -> events.add("z"));
        features.add("a", () -> events.add("a"));
        assertTrue(events.isEmpty());
        features.initialize();
        assertEquals(List.of("z", "a"), events);
        assertEquals(events, features.ids());
        assertThrows(IllegalStateException.class, features::initialize);
        assertThrows(IllegalStateException.class, () -> features.add("late", () -> {}));
    }

    @Test void rejectsInvalidOrDuplicateIds() {
        var features = new Features();
        features.add("first", () -> {});
        assertThrows(IllegalArgumentException.class, () -> features.add("first", () -> {}));
        assertThrows(IllegalArgumentException.class, () -> features.add("Bad Id", () -> {}));
    }

    @Test void startupFailureIdentifiesFeatureAndStopsFollowingCallbacks() {
        var cause = new IllegalArgumentException("test failure");
        var features = new Features();
        features.add("broken", () -> { throw cause; });
        features.add("next", () -> fail("must not run"));
        var error = assertThrows(IllegalStateException.class, features::initialize);
        assertSame(cause, error.getCause());
        assertTrue(error.getMessage().contains("broken"));
        assertThrows(IllegalStateException.class, features::initialize);
    }
}
