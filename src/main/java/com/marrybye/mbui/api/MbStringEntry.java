package com.marrybye.mbui.api;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class MbStringEntry extends MbConfigEntry {

    private final Supplier<String> getter;
    private final Consumer<String> setter;
    private final String defaultValue;
    private String original;
    private String staged;

    MbStringEntry(String labelKey, String commentKey, Supplier<String> getter, Consumer<String> setter,
        String defaultValue) {
        super(labelKey, commentKey);
        this.getter = getter;
        this.setter = setter;
        this.defaultValue = defaultValue == null ? "" : defaultValue;
        String current = getter.get();
        this.original = current == null ? "" : current;
        this.staged = this.original;
    }

    @Override
    public Kind kind() {
        return Kind.STRING;
    }

    @Override
    public String textValue() {
        return staged;
    }

    @Override
    public void textValue(String value) {
        staged = value == null ? "" : value;
    }

    @Override
    public String valueText() {
        return staged;
    }

    @Override
    public boolean isDirty() {
        return !staged.equals(original);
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
