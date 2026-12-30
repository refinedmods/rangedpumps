package com.refinedmods.rangedpumps.common;

import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public final class RangedPumps {
    public static final String ID = "rangedpumps";

    @Nullable
    private static Platform platform;

    private RangedPumps() {
    }

    public static Identifier createIdentifier(final String path) {
        return Identifier.fromNamespaceAndPath(ID, path);
    }

    public static void setPlatform(final Platform platform) {
        if (RangedPumps.platform != null) {
            throw new IllegalStateException("Platform already set");
        }
        RangedPumps.platform = platform;
    }

    public static Platform getPlatform() {
        if (platform == null) {
            throw new IllegalStateException("Platform not set");
        }
        return platform;
    }

    public static Config getConfig() {
        return getPlatform().getConfig();
    }
}
