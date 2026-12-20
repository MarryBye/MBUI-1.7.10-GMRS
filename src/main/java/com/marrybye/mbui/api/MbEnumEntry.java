package com.marrybye.mbui.api;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class MbEnumEntry<E extends Enum<E>> extends MbConfigEntry {

    private final Supplier<E> getter;
    private final Consumer<E> setter;
    private final E defaultValue;
    private final E[] values;
    private E original;
    private E staged;

    MbEnumEntry(String labelKey, String commentKey, Supplier<E> getter, Consumer<E> setter, E defaultValue,
        E[] values) {
        super(labelKey, commentKey);
        this.getter = getter;
        this.setter = setter;
        this.defaultValue = defaultValue;
        this.values = values.clone();
        this.original = getter.get() == null ? defaultValue : getter.get();
        this.staged = this.original;
    }

    @Override
    public Kind kind() {
        return Kind.ENUM;
    }

    @Override
    public void toggle() {
        if (values.length == 0) {
            return;
        }
        int index = 0;
        for (int i = 0; i < values.length; i++) {
            if (values[i] == staged) {
                index = i;
                break;
            }
        }
        staged = values[(index + 1) % values.length];
    }

    @Override
    public String valueText() {
        return staged == null ? "" : staged.name();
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
