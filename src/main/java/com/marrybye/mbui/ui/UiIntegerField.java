package com.marrybye.mbui.ui;

/**
 * Convenience numeric field restricted to whole numbers.
 */
public final class UiIntegerField extends UiNumberField {

    public UiIntegerField() {
        setAllowDecimals(false);
    }
}
