package com.marrybye.mbui.api;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class MbBoolEntry extends MbConfigEntry {

    private final Supplier<Boolean> getter;
    private final Consumer<Boolean> setter;
    private final boolean defaultValue;
    private boolean original;
    private boolean staged;

    MbBoolEntry(String labelKey, String commentKey, Supplier<Boolean> getter, Consumer<Boolean> setter,
        boolean defaultValue) {
        super(labelKey, commentKey);
        this.getter = getter;
        this.setter = setter;
        this.defaultValue = defaultValue;
        this.original = Boolean.TRUE.equals(getter.get());
        this.staged = this.original;
    }

    @Override
    public Kind kind() {
        return Kind.BOOLEAN;
    }

    @Override
    public boolean booleanValue() {
        return staged;
    }

    @Override
    public void toggle() {
        staged = !staged;
    }

    @Override
    public String valueText() {
        return staged ? "true" : "false";
    }

    @Override
    public boolean isDirty() {
        return staged != original;
    }

    @Override
    public void resetToDefault() {
        staged = defaultValue;
    }

    @Override
    public void revert() {
        staged = original;
    }

    @Override
    public void apply() {
        setter.accept(staged);
        original = staged;
    }
}
