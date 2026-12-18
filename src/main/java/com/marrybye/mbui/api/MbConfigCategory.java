package com.marrybye.mbui.api;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.marrybye.mbui.ui.UiIcon;

/**
 * A configuration category. A category with children acts as a submenu; a
 * category with entries is a leaf that shows options in the right panel.
 */
public final class MbConfigCategory {

    private final String id;
    private final String labelKey;
    private final UiIcon icon;
    private final List<MbConfigEntry> entries = new ArrayList<MbConfigEntry>();
    private final List<MbConfigCategory> children = new ArrayList<MbConfigCategory>();

    MbConfigCategory(String id, String labelKey, UiIcon icon) {
        this.id = id;
        this.labelKey = labelKey;
        this.icon = icon;
    }

    public String id() {
        return id;
    }

    public String labelKey() {
        return labelKey;
    }

    public UiIcon icon() {
        return icon;
    }

    public List<MbConfigEntry> entries() {
        return Collections.unmodifiableList(entries);
    }

    public List<MbConfigCategory> children() {
        return Collections.unmodifiableList(children);
    }

    public boolean hasChildren() {
        return !children.isEmpty();
    }

    void add(MbConfigEntry entry) {
        entries.add(entry);
    }

    void addChild(MbConfigCategory child) {
        children.add(child);
    }
}
