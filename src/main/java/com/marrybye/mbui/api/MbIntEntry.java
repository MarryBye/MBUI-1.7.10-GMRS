package com.marrybye.mbui.api;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class MbIntEntry extends MbConfigEntry {

    private final Supplier<Integer> getter;
    private final Consumer<Integer> setter;
    private final int defaultValue;
    private final int min;
    private final int max;
    private final int step;
    private int original;
    private int staged;

    MbIntEntry(String labelKey, String commentKey, Supplier<Integer> getter, Consumer<Integer> setter, int defaultValue,
        int min, int max, int step) {
        super(labelKey, commentKey);
        this.getter = getter;
        this.setter = setter;
        this.defaultValue = defaultValue;
        this.min = min;
        this.max = max;
        this.step = Math.max(1, step);
        Integer current = getter.get();
        this.original = current == null ? defaultValue : current;
        this.staged = this.original;
    }

    @Override
    public Kind kind() {
        return Kind.INTEGER;
    }

    @Override
    public double minValue() {
        return min;
    }

    @Override
    public double maxValue() {
        return max;
    }

    @Override
    public double numericValue() {
        return staged;
    }

    @Override
    public void numericValue(double value) {
        int snapped = min + (int) Math.round((value - min) / step) * step;
        staged = Math.max(min, Math.min(max, snapped));
    }

    @Override
    public float sliderValue() {
        if (max == min) {
            return 0.0F;
        }
        return (staged - min) / (float) (max - min);
    }

    @Override
    public void sliderValue(float value) {
        int raw = Math.round(min + value * (max - min));
        int snapped = min + Math.round((raw - min) / (float) step) * step;
        staged = Math.max(min, Math.min(max, snapped));
    }

    @Override
    public String valueText() {
        return String.valueOf(staged);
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
