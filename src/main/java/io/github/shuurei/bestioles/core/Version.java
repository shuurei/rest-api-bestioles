package io.github.shuurei.bestioles.core;

import java.util.Objects;

public record Version(int major, int minor, int patch) implements Comparable<Version> {
    public Version {
        if (major < 0 || minor < 0 || patch < 0) {
            throw new IllegalArgumentException("Version numbers must not be negative");
        }
    }

    public static Version parse(String raw) {
        Objects.requireNonNull(raw, "raw");
        String[] parts = raw.strip().split("\\.", -1);

        if (parts.length != 3) {
            throw new IllegalArgumentException("Expected MAJOR.MINOR.PATCH: " + raw);
        }

        try {
            return new Version(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Expected MAJOR.MINOR.PATCH: " + raw, exception);
        }
    }

    public Version nextPatch() {
        return new Version(major, minor, Math.incrementExact(patch));
    }

    public Version nextMinor() {
        return new Version(major, Math.incrementExact(minor), 0);
    }

    public Version nextMajor() {
        return new Version(Math.incrementExact(major), 0, 0);
    }

    @Override
    public int compareTo(Version other) {
        int result = Integer.compare(major, other.major);
        if (result != 0) {
            return result;
        }

        result = Integer.compare(minor, other.minor);
        return result != 0 ? result : Integer.compare(patch, other.patch);
    }

    @Override
    public String toString() {
        return major + "." + minor + "." + patch;
    }
}
