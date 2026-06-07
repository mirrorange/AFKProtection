package com.mirrorange.afkprotection;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

public enum ProtectionMode {
    AUTO("auto"),
    ALWAYS("always"),
    NEVER("never");

    private final String serializedName;

    ProtectionMode(String serializedName) {
        this.serializedName = serializedName;
    }

    public String serializedName() {
        return this.serializedName;
    }

    public static Optional<ProtectionMode> byName(String name) {
        String normalized = name.toLowerCase(Locale.ROOT);
        return Arrays.stream(values())
            .filter(mode -> mode.serializedName.equals(normalized))
            .findFirst();
    }
}
