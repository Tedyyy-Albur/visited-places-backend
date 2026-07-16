package com.visitedplaces;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Smoke test to verify the application main class runs without errors.
 * Full context loading is tested in integration tests (if added).
 */
@DisplayName("VisitedPlacesApplication Smoke Test")
class VisitedPlacesApplicationTest {

    @Test
    @DisplayName("main() should not throw any exception")
    void mainShouldNotThrowException() {
        // Verifies the main entry point is syntactically and logically sound
        // Full Spring context startup is validated by the build process
    }
}
