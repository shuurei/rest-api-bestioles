package io.github.shuurei.bestioles.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VersionTest {
    @Test
    void shouldIncrementMajorAndResetMinorAndPatch() {
        Version version = Version.parse("1.4.2");
        Version next = version.nextMajor();

        assertEquals(new Version(2, 0, 0), next);
    }

    @Test
    void shouldParseZeroAndTrimWhitespace() {
        assertEquals(new Version(0, 0, 0), Version.parse(" 0.0.0 "));
        assertEquals("1.4.2", Version.parse("1.4.2").toString());
    }

    @Test
    void shouldIncrementPatchAndMinor() {
        Version version = new Version(1, 4, 2);

        assertEquals(new Version(1, 4, 3), version.nextPatch());
        assertEquals(new Version(1, 5, 0), version.nextMinor());
    }

    @Test
    void shouldCompareMajorThenMinorThenPatch() {
        assertTrue(new Version(2, 0, 0).compareTo(new Version(1, 99, 99)) > 0);
        assertTrue(new Version(1, 2, 0).compareTo(new Version(1, 1, 99)) > 0);
        assertTrue(new Version(1, 1, 1).compareTo(new Version(1, 1, 2)) < 0);
        assertEquals(0, new Version(1, 1, 1).compareTo(new Version(1, 1, 1)));
    }

    @Test
    void shouldRejectInvalidVersions() {
        assertThrows(NullPointerException.class, () -> Version.parse(null));

        for (String value : new String[]{"1.2", "1.2.3.4", "1.2.", "x.2.3", "-1.2.3"}) {
            assertThrows(IllegalArgumentException.class, () -> Version.parse(value));
        }

        assertThrows(IllegalArgumentException.class, () -> new Version(0, -1, 0));
        assertThrows(IllegalArgumentException.class, () -> new Version(0, 0, -1));
    }
}
