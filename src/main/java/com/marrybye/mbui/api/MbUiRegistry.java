package com.marrybye.mbui.api;

import java.util.HashMap;
import java.util.Map;

public final class MbUiRegistry {

    private static final Map<String, MbConfigScreenProvider> PROVIDERS = new HashMap<String, MbConfigScreenProvider>();

    private MbUiRegistry() {}

    public static void register(MbConfigScreenProvider provider) {
        if (provider == null || provider.getModId() == null
            || provider.getModId()
                .isEmpty()) {
            return;
        }
        PROVIDERS.put(provider.getModId(), provider);
    }

    public static MbConfigScreenProvider get(String modId) {
        return PROVIDERS.get(modId);
    }
}
