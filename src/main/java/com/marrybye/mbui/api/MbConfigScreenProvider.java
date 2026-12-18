package com.marrybye.mbui.api;

/**
 * Implemented once per mod. The provider is registered during preInit and
 * describes the options that should appear in the shared screen.
 */
public interface MbConfigScreenProvider {

    String getModId();

    String getTitleKey();

    void build(MbConfigScreenBuilder builder);
}
