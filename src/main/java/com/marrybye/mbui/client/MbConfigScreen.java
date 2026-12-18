package com.marrybye.mbui.client;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import com.marrybye.mbui.api.MbConfigCategory;
import com.marrybye.mbui.api.MbConfigEntry;
import com.marrybye.mbui.api.MbConfigScreenBuilder;
import com.marrybye.mbui.api.MbConfigScreenProvider;
import com.marrybye.mbui.api.MbUiRegistry;
import com.marrybye.mbui.ui.UiAccordion;
import com.marrybye.mbui.ui.UiBackground;
import com.marrybye.mbui.ui.UiBreadcrumb;
import com.marrybye.mbui.ui.UiButton;
import com.marrybye.mbui.ui.UiComponent;
import com.marrybye.mbui.ui.UiConfigLayout;
import com.marrybye.mbui.ui.UiIcons;
import com.marrybye.mbui.ui.UiModal;
import com.marrybye.mbui.ui.UiNumberField;
import com.marrybye.mbui.ui.UiOptionRow;
import com.marrybye.mbui.ui.UiPanel;
import com.marrybye.mbui.ui.UiScrollList;
import com.marrybye.mbui.ui.UiText;
import com.marrybye.mbui.ui.UiTextField;
import com.marrybye.mbui.ui.UiTheme;
import com.marrybye.mbui.ui.UiToggle;
import com.marrybye.mbui.ui.UiTooltip;

/**
 * Composes the shared configuration screen from dumb MBUI components. The
 * category list is an accordion tree (parent text buttons expand their
 * indented children), while the right panel shows the selected leaf's options.
 */
public class MbConfigScreen extends GuiScreen {

    private final GuiScreen parentScreen;
    private final String modId;

    private MbConfigScreenProvider provider;
    private MbConfigScreenBuilder builder;
    private UiConfigLayout layout;

    private MbConfigCategory selectedCategory;
    private final Set<String> expandedCategoryIds = new HashSet<String>();
    private boolean categoriesBuilt;

    private final UiBackground background = new UiBackground();
    private final UiBreadcrumb breadcrumb = new UiBreadcrumb();
    private final UiPanel leftPanel = new UiPanel();
    private final UiPanel rightPanel = new UiPanel();
    private final UiAccordion categoryAccordion = new UiAccordion().setRowHeight(UiTheme.CATEGORY_HEIGHT)
        .setGap(UiTheme.CATEGORY_GAP)
        .setIndent(10)
        .setPadding(2);
    private final UiScrollList optionList = new UiScrollList().setRowHeight(UiTheme.ROW_HEIGHT);
    private final UiText hint = new UiText("").setShadow(true)
        .setColor(UiTheme.TEXT_MUTED);
    private final UiButton resetButton = new UiButton("").setIcon(UiIcons.REFRESH);
    private final UiButton applyButton = new UiButton("").setIcon(UiIcons.CHECK);
    private final UiButton closeButton = new UiButton("").setIcon(UiIcons.CROSS);
    private final UiText changedText = new UiText("").setShadow(true);
    private final UiModal modal = new UiModal();

    private final List<UiOptionRow> rows = new ArrayList<UiOptionRow>();

    public MbConfigScreen(GuiScreen parentScreen, String modId) {
        this.parentScreen = parentScreen;
        this.modId = modId;
    }

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        buttonList.clear();

        provider = MbUiRegistry.get(modId);
        if (builder == null && provider != null) {
            builder = new MbConfigScreenBuilder(provider.getModId(), provider.getTitleKey());
            provider.build(builder);
            categoriesBuilt = false;
        }
        layout = UiConfigLayout.compute(width, height);

        background.x = 0;
        background.y = 0;
        background.width = width;
        background.height = height;

        breadcrumb.x = layout.margin;
        breadcrumb.y = layout.breadcrumbY;
        breadcrumb.width = width - layout.margin * 2;
        breadcrumb.height = 12;

        leftPanel.x = layout.leftX;
        leftPanel.y = layout.leftY;
        leftPanel.width = layout.leftWidth;
        leftPanel.height = layout.leftHeight;
        leftPanel.clearChildren()
            .add(categoryAccordion);

        rightPanel.x = layout.rightX;
        rightPanel.y = layout.rightY;
        rightPanel.width = layout.rightWidth;
        rightPanel.height = layout.rightHeight;
        rightPanel.clearChildren()
            .add(optionList);

        categoryAccordion.x = leftPanel.contentX();
        categoryAccordion.y = leftPanel.contentY();
        categoryAccordion.width = leftPanel.contentWidth();
        categoryAccordion.height = leftPanel.contentHeight();

        optionList.x = rightPanel.contentX();
        optionList.y = rightPanel.contentY();
        optionList.width = rightPanel.contentWidth();
        optionList.height = rightPanel.contentHeight();

        hint.x = rightPanel.contentX() + 2;
        hint.y = rightPanel.contentY() + 4;
        hint.width = Math.max(0, rightPanel.contentWidth() - 4);
        hint.setWrapWidth(hint.width);

        int buttonY = layout.buttonY;
        closeButton.height = UiTheme.BUTTON_HEIGHT;
        closeButton.setLabel(translate("mbui.gui.close"));
        closeButton.setOnPress(new Runnable() {

            @Override
            public void run() {
                requestClose();
            }
        });

        applyButton.height = UiTheme.BUTTON_HEIGHT;
        applyButton.setLabel(translate("mbui.gui.apply"));
        applyButton.setOnPress(new Runnable() {

            @Override
            public void run() {
                blurTextFields();
                builder.apply();
                refreshRows();
            }
        });

        resetButton.height = UiTheme.BUTTON_HEIGHT;
        resetButton.setLabel(translate("mbui.gui.reset"));
        resetButton.setOnPress(new Runnable() {

            @Override
            public void run() {
                blurTextFields();
                builder.resetAll();
                refreshRows();
            }
        });

        int gap = 4;
        int closeWidth = closeButton.preferredWidth();
        int applyWidth = applyButton.preferredWidth();
        int resetWidth = resetButton.preferredWidth();
        closeButton.x = width - layout.margin - closeWidth;
        closeButton.y = buttonY;
        closeButton.width = closeWidth;
        applyButton.x = closeButton.x - gap - applyWidth;
        applyButton.y = buttonY;
        applyButton.width = applyWidth;
        resetButton.x = applyButton.x - gap - resetWidth;
        resetButton.y = buttonY;
        resetButton.width = resetWidth;

        changedText.x = layout.margin;
        changedText.y = buttonY + 6;
        changedText.width = Math.max(0, resetButton.x - layout.margin - 8);
        changedText.height = 10;
        changedText.setTrimWidth(changedText.width);

        modal.setPanelSize(Math.min(310, width - 30), 122);
        modal.setTitle(translate("mbui.gui.unsaved.title"));
        modal.setMessage(translate("mbui.gui.unsaved.message"));
        modal.setStayLabel(translate("mbui.gui.unsaved.stay"));
        modal.setLeaveLabel(translate("mbui.gui.unsaved.leave"));
        modal.setOnLeave(new Runnable() {

            @Override
            public void run() {
                builder.revertAll();
                mc.displayGuiScreen(parentScreen);
            }
        });

        if (builder != null && selectedCategory == null && !categoriesBuilt) {
            selectInitialCategory();
        }
        if (builder != null) {
            buildCategories();
        } else {
            categoryAccordion.clearItems();
            categoriesBuilt = true;
        }
        rebuildAll();
    }

    private void selectInitialCategory() {
        List<MbConfigCategory> path = new ArrayList<MbConfigCategory>();
        MbConfigCategory leaf = findFirstLeaf(builder.categories(), path);
        if (leaf == null) {
            return;
        }
        for (MbConfigCategory ancestor : path) {
            if (ancestor != leaf && ancestor.hasChildren()) {
                expandedCategoryIds.add(ancestor.id());
            }
        }
        selectedCategory = leaf;
    }

    private MbConfigCategory findFirstLeaf(List<MbConfigCategory> categories, List<MbConfigCategory> path) {
        for (MbConfigCategory category : categories) {
            path.add(category);
            if (category.hasChildren()) {
                MbConfigCategory found = findFirstLeaf(category.children(), path);
                if (found != null) {
                    return found;
                }
            } else {
                return category;
            }
            path.remove(path.size() - 1);
        }
        return null;
    }

    private void buildCategories() {
        categoryAccordion.clearItems();
        if (builder != null) {
            for (MbConfigCategory category : builder.categories()) {
                addCategoryItem(null, category);
            }
            categoryAccordion.setSelected(selectedCategory == null ? "" : selectedCategory.id());
        }
        categoriesBuilt = true;
    }

    private UiAccordion.Item addCategoryItem(UiAccordion.Item parent, final MbConfigCategory category) {
        final UiAccordion.Item item = parent == null
            ? categoryAccordion.addItem(category.id(), translate(category.labelKey()), category.icon())
            : categoryAccordion.addChild(parent, category.id(), translate(category.labelKey()), category.icon());
        item.setExpanded(expandedCategoryIds.contains(category.id()));
        item.setOnPress(new Runnable() {

            @Override
            public void run() {
                if (category.hasChildren()) {
                    if (item.isExpanded()) {
                        expandedCategoryIds.add(category.id());
                    } else {
                        expandedCategoryIds.remove(category.id());
                    }
                }
                selectCategory(category);
            }
        });
        for (MbConfigCategory child : category.children()) {
            addCategoryItem(item, child);
        }
        return item;
    }

    private void selectCategory(MbConfigCategory category) {
        selectedCategory = category;
        categoryAccordion.setSelected(category == null ? "" : category.id());
        rebuildBreadcrumb();
        rebuildRows();
        updateStatus();
    }

    private void rebuildAll() {
        rebuildBreadcrumb();
        if (selectedCategory != null) {
            categoryAccordion.setSelected(selectedCategory.id());
        }
        rebuildRows();
        updateStatus();
    }

    private void rebuildBreadcrumb() {
        List<UiBreadcrumb.Segment> segments = new ArrayList<UiBreadcrumb.Segment>();
        String title = provider == null ? translate("mbui.gui.not_registered") : translate(provider.getTitleKey());
        segments.add(new UiBreadcrumb.Segment(title, new Runnable() {

            @Override
            public void run() {
                selectCategory(null);
            }
        }));
        if (selectedCategory != null) {
            List<MbConfigCategory> path = new ArrayList<MbConfigCategory>();
            if (findPath(
                builder == null ? new ArrayList<MbConfigCategory>() : builder.categories(),
                selectedCategory,
                path)) {
                for (int i = 0; i < path.size(); i++) {
                    final MbConfigCategory category = path.get(i);
                    boolean current = i == path.size() - 1;
                    segments
                        .add(new UiBreadcrumb.Segment(translate(category.labelKey()), current ? null : new Runnable() {

                            @Override
                            public void run() {
                                selectCategory(category);
                            }
                        }));
                }
            }
        }
        breadcrumb.setSegments(segments);
    }

    private boolean findPath(List<MbConfigCategory> categories, MbConfigCategory target, List<MbConfigCategory> path) {
        for (MbConfigCategory category : categories) {
            path.add(category);
            if (category == target) {
                return true;
            }
            if (category.hasChildren() && findPath(category.children(), target, path)) {
                return true;
            }
            path.remove(path.size() - 1);
        }
        return false;
    }

    private void rebuildRows() {
        rows.clear();
        if (builder == null) {
            hint.setText(translate("mbui.gui.not_registered"));
            hint.visible = true;
            optionList.setChildren(new ArrayList<UiComponent>());
            return;
        }
        if (selectedCategory == null) {
            hint.setText(translate("mbui.gui.select_category"));
            hint.visible = true;
            optionList.setChildren(new ArrayList<UiComponent>());
            return;
        }
        if (selectedCategory.entries()
            .isEmpty()) {
            hint.setText(translate("mbui.gui.empty_category"));
            hint.visible = true;
            optionList.setChildren(new ArrayList<UiComponent>());
            return;
        }
        hint.visible = false;
        for (MbConfigEntry entry : selectedCategory.entries()) {
            rows.add(buildRow(entry));
        }
        optionList.setScroll(0);
        optionList.setChildren(new ArrayList<UiComponent>(rows));
    }

    private UiOptionRow buildRow(final MbConfigEntry entry) {
        final UiOptionRow row = new UiOptionRow(labelFor(entry));
        row.setControlWidth(controlWidthFor(entry));
        String comment = translate(entry.commentKey());
        if (!comment.equals(entry.commentKey())) {
            row.setTooltip(comment);
        }
        if (entry.isNumeric()) {
            String range = StatCollector.translateToLocalFormatted(
                entry.allowsDecimals() ? "mbui.gui.range.decimal" : "mbui.gui.range.integer",
                formatNumber(entry.minValue()),
                formatNumber(entry.maxValue()));
            row.setTooltip(
                row.getTooltip()
                    .isEmpty() ? range : row.getTooltip() + "\n" + range);
        }

        switch (entry.kind()) {
            case BOOLEAN: {
                final UiToggle toggle = new UiToggle(entry.booleanValue());
                toggle.setOnChange(value -> {
                    if (entry.booleanValue() != value) {
                        entry.toggle();
                    }
                    refreshRows();
                });
                row.setControl(toggle);
                break;
            }
            case INTEGER:
            case DECIMAL: {
                final UiNumberField input = new UiNumberField().setRange(entry.minValue(), entry.maxValue())
                    .setAllowDecimals(entry.allowsDecimals())
                    .setValue(entry.numericValue());
                input.setOnChange(value -> {
                    entry.numericValue(value);
                    refreshRows();
                });
                row.setControl(input);
                break;
            }
            case STRING: {
                final UiTextField field = new UiTextField();
                field.setText(entry.textValue());
                field.setOnChange(value -> {
                    entry.textValue(value);
                    refreshRows();
                });
                row.setControl(field);
                break;
            }
            case ENUM: {
                final UiButton button = new UiButton(entry.valueText());
                button.setOnPress(() -> {
                    entry.toggle();
                    button.setLabel(entry.valueText());
                    refreshRows();
                });
                row.setControl(button);
                break;
            }
            default:
                break;
        }
        return row;
    }

    private int controlWidthFor(MbConfigEntry entry) {
        switch (entry.kind()) {
            case BOOLEAN:
                return UiTheme.TOGGLE_WIDTH;
            case ENUM:
                return 100;
            case STRING:
                return 130;
            case INTEGER:
            case DECIMAL:
            default:
                return UiTheme.NUMBER_FIELD_WIDTH;
        }
    }

    private String labelFor(MbConfigEntry entry) {
        String label = translate(entry.labelKey());
        if (entry.isDirty()) {
            return EnumChatFormatting.YELLOW + "* " + EnumChatFormatting.RESET + EnumChatFormatting.ITALIC + label;
        }
        return label;
    }

    private void refreshRows() {
        if (builder == null) {
            updateStatus();
            return;
        }
        if (selectedCategory != null) {
            List<MbConfigEntry> entries = selectedCategory.entries();
            for (int i = 0; i < rows.size() && i < entries.size(); i++) {
                MbConfigEntry entry = entries.get(i);
                UiOptionRow row = rows.get(i);
                row.setLabel(labelFor(entry));
                updateControl(row, entry);
            }
        }
        updateStatus();
    }

    private void updateControl(UiOptionRow row, MbConfigEntry entry) {
        if (row.getControl() instanceof UiToggle) {
            ((UiToggle) row.getControl()).setValue(entry.booleanValue());
        } else if (row.getControl() instanceof UiNumberField) {
            UiNumberField input = (UiNumberField) row.getControl();
            if (!input.isFocused()) {
                input.setValue(entry.numericValue());
            }
        } else if (row.getControl() instanceof UiTextField) {
            UiTextField field = (UiTextField) row.getControl();
            if (!field.isFocused()) {
                field.setText(entry.textValue());
            }
        } else if (row.getControl() instanceof UiButton) {
            ((UiButton) row.getControl()).setLabel(entry.valueText());
        }
    }

    private void updateStatus() {
        int changes = builder == null ? 0 : builder.changedCount();
        applyButton.enabled = builder != null && changes > 0;
        resetButton.enabled = builder != null;
        changedText.setText(
            changes == 0 ? translate("mbui.gui.no_changes")
                : StatCollector.translateToLocalFormatted("mbui.gui.changed", changes));
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        background.render(mouseX, mouseY);
        breadcrumb.render(mouseX, mouseY);
        leftPanel.render(mouseX, mouseY);
        rightPanel.render(mouseX, mouseY);
        if (hint.visible) {
            hint.render(mouseX, mouseY);
        }

        resetButton.render(mouseX, mouseY);
        applyButton.render(mouseX, mouseY);
        closeButton.render(mouseX, mouseY);
        changedText.render(mouseX, mouseY);

        UiOptionRow hovered = hoveredRow(mouseX, mouseY);
        if (hovered != null && !hovered.getTooltip()
            .isEmpty() && !modal.isOpen()) {
            List<String> lines = new ArrayList<String>();
            for (String line : hovered.getTooltip()
                .split("\n")) {
                if (line.isEmpty()) {
                    continue;
                }
                lines.addAll(fontRendererObj.listFormattedStringToWidth(line, 200));
            }
            UiTooltip.draw(lines, mouseX, mouseY);
        }

        modal.width = width;
        modal.height = height;
        modal.render(mouseX, mouseY);
    }

    private UiOptionRow hoveredRow(int mouseX, int mouseY) {
        if (selectedCategory == null || !optionList.visible || !optionList.contains(mouseX, mouseY)) {
            return null;
        }
        for (UiOptionRow row : rows) {
            if (row.isHovered(mouseX, mouseY)) {
                return row;
            }
        }
        return null;
    }

    @Override
    public void updateScreen() {
        categoryAccordion.tick();
        optionList.tick();
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        if (modal.isOpen()) {
            modal.mouseClicked(mouseX, mouseY, button);
            return;
        }
        blurTextFields();
        if (breadcrumb.mouseClicked(mouseX, mouseY, button)) {
            return;
        }
        if (leftPanel.mouseClicked(mouseX, mouseY, button)) {
            return;
        }
        if (rightPanel.mouseClicked(mouseX, mouseY, button)) {
            return;
        }
        if (resetButton.mouseClicked(mouseX, mouseY, button) || applyButton.mouseClicked(mouseX, mouseY, button)
            || closeButton.mouseClicked(mouseX, mouseY, button)) {
            return;
        }
        super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void mouseMovedOrUp(int mouseX, int mouseY, int button) {
        if (modal.isOpen()) {
            modal.mouseReleased(mouseX, mouseY, button);
            return;
        }
        leftPanel.mouseReleased(mouseX, mouseY, button);
        rightPanel.mouseReleased(mouseX, mouseY, button);
        resetButton.mouseReleased(mouseX, mouseY, button);
        applyButton.mouseReleased(mouseX, mouseY, button);
        closeButton.mouseReleased(mouseX, mouseY, button);
        super.mouseMovedOrUp(mouseX, mouseY, button);
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int button, long timeSinceLastClick) {
        if (!modal.isOpen()) {
            rightPanel.mouseDragged(mouseX, mouseY, button, timeSinceLastClick);
        }
        super.mouseClickMove(mouseX, mouseY, button, timeSinceLastClick);
    }

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        if (modal.isOpen()) {
            return;
        }
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0) {
            return;
        }
        int mouseX = Mouse.getEventX() * width / mc.displayWidth;
        int mouseY = height - Mouse.getEventY() * height / mc.displayHeight - 1;
        if (leftPanel.contains(mouseX, mouseY)) {
            categoryAccordion.mouseScrolled(wheel);
        } else if (rightPanel.contains(mouseX, mouseY)) {
            optionList.mouseScrolled(wheel);
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (modal.isOpen()) {
            if (keyCode == Keyboard.KEY_ESCAPE) {
                modal.close();
            }
            return;
        }
        if (keyCode == Keyboard.KEY_ESCAPE) {
            requestClose();
            return;
        }
        optionList.keyTyped(typedChar, keyCode);
    }

    private void requestClose() {
        blurTextFields();
        if (builder != null && builder.hasChanges()) {
            modal.open();
        } else {
            mc.displayGuiScreen(parentScreen);
        }
    }

    private void blurTextFields() {
        for (UiOptionRow row : rows) {
            UiComponent control = row.getControl();
            if (control instanceof UiNumberField) {
                ((UiNumberField) control).setFocused(false);
            } else if (control instanceof UiTextField) {
                ((UiTextField) control).setFocused(false);
            }
        }
    }

    private static String formatNumber(double value) {
        if (value == Math.rint(value)) {
            return String.valueOf((long) value);
        }
        String text = String.format(Locale.ROOT, "%.2f", value);
        while (text.endsWith("0")) {
            text = text.substring(0, text.length() - 1);
        }
        if (text.endsWith(".")) {
            text = text.substring(0, text.length() - 1);
        }
        return text;
    }

    private String translate(String key) {
        return StatCollector.translateToLocal(key);
    }
}
