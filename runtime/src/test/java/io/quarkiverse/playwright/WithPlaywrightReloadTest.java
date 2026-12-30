package io.quarkiverse.playwright;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import io.quarkus.test.common.PathTestHelper;
import io.quarkus.test.common.TestResourceManager;
import io.quarkus.test.common.TestResourceManager.TestResourceComparisonInfo;
import io.quarkus.test.common.TestResourceScope;

/**
 * Verifies when Quarkus restarts the application between {@link WithPlaywright} test classes.
 */
class WithPlaywrightReloadTest {

    @WithPlaywright(args = { "--disable-gpu", "--mute-audio" })
    static class First {
    }

    @WithPlaywright(args = { "--disable-gpu", "--mute-audio" })
    static class SameAsFirst {
    }

    @WithPlaywright(browser = WithPlaywright.Browser.FIREFOX)
    static class Different {
    }

    @Test
    void identicalAnnotationsShareTheApplication() {
        final Set<TestResourceComparisonInfo> first = resources(First.class);
        final Set<TestResourceComparisonInfo> same = resources(SameAsFirst.class);

        assertFalse(TestResourceManager.testResourcesRequireReload(first, same));
        assertEquals(TestResourceManager.getReloadGroupIdentifier(first),
                TestResourceManager.getReloadGroupIdentifier(same));
    }

    @Test
    void differentAnnotationsRestartTheApplication() {
        final Set<TestResourceComparisonInfo> first = resources(First.class);
        final Set<TestResourceComparisonInfo> different = resources(Different.class);

        assertTrue(TestResourceManager.testResourcesRequireReload(first, different));
        assertNotEquals(TestResourceManager.getReloadGroupIdentifier(first),
                TestResourceManager.getReloadGroupIdentifier(different));
    }

    /**
     * A {@link TestResourceScope#GLOBAL} resource would also be started for test classes without the annotation.
     */
    @Test
    void resourceIsNotGlobal() {
        final Set<TestResourceComparisonInfo> resources = resources(First.class);

        assertEquals(1, resources.size());
        assertNotEquals(TestResourceScope.GLOBAL, resources.iterator().next().scope());
    }

    private static Set<TestResourceComparisonInfo> resources(Class<?> testClass) {
        return TestResourceManager.testResourceComparisonInfo(testClass,
                PathTestHelper.getTestClassesLocation(testClass), List.of());
    }
}
