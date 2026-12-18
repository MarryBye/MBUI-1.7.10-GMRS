package com.marrybye.mbui.api;

import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class MbDecimalEntry extends MbConfigEntry {

    private final Supplier<Float> getter;
    private final Consumer<Float> setter;
    private final float defaultValue;
    private final float min;
    private final float max;
    private final float step;
    private float original;
    private float staged;

    MbDecimalEntry(String labelKey, String commentKey, Supplier<Float> getter, Consumer<Float> setter,
        float defaultValue, float min, float max, float step) {
        super(labelKey, commentKey);
        this.getter = getter;
        this.setter = setter;
        this.defaultValue = defaultValue;
        this.min = min;
        this.max = max;
        this.step = Math.max(0.0001F, step);
        Float current = getter.get();
        this.original = current == null ? defaultValue : current;
        this.staged = this.original;
    }

    @Override
    public Kind kind() {
        return Kind.DECIMAL;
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
    public boolean allowsDecimals() {
        return true;
    }

    @Override
    public double numericValue() {
        return staged;
    }

    @Override
    public void numericValue(double value) {
        float snapped = (float) (min + Math.round((value - min) / step) * step);
        staged = Math.max(min, Math.min(max, snapped));
    }

    @Override
    public float sliderValue() {
        if (max == min) {
            return 0.0F;
        }
        return (staged - min) / (max - min);
    }

    @Override
    public void sliderValue(float value) {
        float raw = min + value * (max - min);
        float snapped = min + Math.round((raw - min) / step) * step;
        staged = Math.max(min, Math.min(max, snapped));
    }

    @Override
    public String valueText() {
        return String.format(Locale.ROOT, "%.2f", staged);
    }

    @Override
    public boolean isDirty() {
        return Float.compare(staged, original) != 0;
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
