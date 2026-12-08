package team.laniakea.zazoomlenie;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ScrollableLayout;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;

public final class ZoomSettingsScreen extends Screen {
    private static final int ROW_HEIGHT = 22;
    private static final int SECTION_HEIGHT = 14;
    private static final int RESET_BUTTON_WIDTH = 52;
    private static final int ROW_GAP = 4;
    private final Screen parent;
    private final List<AbstractWidget> contentWidgets = new ArrayList<>();
    private final List<KeyBindingRow> keyBindingRows = new ArrayList<>();
    private KeyMapping waitingForKeyMapping;

    public ZoomSettingsScreen(Screen parent) {
        super(Component.translatable("screen.zazoomlenie.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        Component title = Component.translatable("screen.zazoomlenie.title");
        int titleWidth = font.width(title);
        addRenderableWidget(new StringWidget(
                (width - titleWidth) / 2, 8, titleWidth, 20, title, font
        ));

        int layoutWidth = Math.min(800, width - 40);
        int columnGap = 16;
        int columnWidth = (layoutWidth - columnGap) / 2;
        int left = (width - layoutWidth) / 2;
        int right = left + columnWidth + columnGap;
        int controlWidth = columnWidth - RESET_BUTTON_WIDTH - ROW_GAP;
        int leftResetX = left + controlWidth + ROW_GAP;
        int rightResetX = right + controlWidth + ROW_GAP;
        int headingY = 32;
        ZoomSettings settings = ZaZOOMlenie.SETTINGS;
        ZoomSettings defaults = new ZoomSettings();
        contentWidgets.clear();
        keyBindingRows.clear();

        addSectionHeading("screen.zazoomlenie.section.gameplay", left, headingY, columnWidth);
        addSectionHeading("screen.zazoomlenie.section.screen", right, headingY, columnWidth);

        int gameplayY = headingY + SECTION_HEIGHT;
        addToggle("screen.zazoomlenie.gameplay_zoom_enabled", left, gameplayY, controlWidth, leftResetX,
                () -> settings.gameplayZoomEnabled, defaults.gameplayZoomEnabled,
                value -> settings.gameplayZoomEnabled = value);
        gameplayY += ROW_HEIGHT;
        addKeyBindingRow(ZaZOOMlenie.ZOOM_KEY, left, gameplayY, columnWidth);
        gameplayY += ROW_HEIGHT;
        NumberSlider[] gameplayZoomSliders = new NumberSlider[2];
        gameplayZoomSliders[0] = addSlider(
                "screen.zazoomlenie.default_zoom", left, gameplayY, controlWidth, leftResetX,
                settings.defaultZoom, defaults.defaultZoom,
                1.0, 15.0, 0.5, 1, value -> {
                    settings.defaultZoom = value;
                    if (settings.maxZoom < value) {
                        gameplayZoomSliders[1].setSelectedValue(value);
                    }
                });
        gameplayY += ROW_HEIGHT;
        gameplayZoomSliders[1] = addSlider(
                "screen.zazoomlenie.max_zoom", left, gameplayY, controlWidth, leftResetX,
                settings.maxZoom, defaults.maxZoom,
                1.0, 10000.0, 1.0, 0, value -> {
                    settings.maxZoom = value;
                    if (settings.defaultZoom > value) {
                        gameplayZoomSliders[0].setSelectedValue(value);
                    }
                });
        gameplayY += ROW_HEIGHT;
        addSlider("screen.zazoomlenie.world_scroll_sensitivity", left, gameplayY, controlWidth, leftResetX,
                settings.worldScrollSensitivity, defaults.worldScrollSensitivity,
                0.1, 5.0, 0.1, 1,
                value -> settings.worldScrollSensitivity = value);
        gameplayY += ROW_HEIGHT;
        addToggle("screen.zazoomlenie.zoom_animation_enabled", left, gameplayY, controlWidth, leftResetX,
                () -> settings.zoomAnimationEnabled, defaults.zoomAnimationEnabled,
                value -> settings.zoomAnimationEnabled = value);
        gameplayY += ROW_HEIGHT;
        addSlider("screen.zazoomlenie.transition_speed", left, gameplayY, controlWidth, leftResetX,
                settings.transitionSpeed, defaults.transitionSpeed,
                Double.MIN_VALUE, 5.0, 0.0, 2, value -> settings.transitionSpeed = value);
        gameplayY += ROW_HEIGHT;
        addToggle("screen.zazoomlenie.allow_zoom_out", left, gameplayY, controlWidth, leftResetX,
                () -> settings.allowZoomOut, defaults.allowZoomOut,
                value -> settings.allowZoomOut = value);
        gameplayY += ROW_HEIGHT;
        addToggle("screen.zazoomlenie.resume_zoom", left, gameplayY, controlWidth, leftResetX,
                () -> settings.resumeZoom, defaults.resumeZoom,
                value -> settings.resumeZoom = value);
        gameplayY += ROW_HEIGHT;
        addToggle("screen.zazoomlenie.cinematic_camera_enabled", left, gameplayY, controlWidth, leftResetX,
                () -> settings.cinematicCameraEnabled, defaults.cinematicCameraEnabled,
                value -> settings.cinematicCameraEnabled = value);

        int screenY = headingY + SECTION_HEIGHT;
        addToggle("screen.zazoomlenie.screen_zoom_enabled", right, screenY, controlWidth, rightResetX,
                () -> settings.screenZoomEnabled, defaults.screenZoomEnabled,
                value -> settings.screenZoomEnabled = value);
        screenY += ROW_HEIGHT;
        addKeyBindingRow(ZaZOOMlenie.SCREEN_ZOOM_KEY, right, screenY, columnWidth);
        screenY += ROW_HEIGHT;
        NumberSlider[] screenZoomSliders = new NumberSlider[2];
        screenZoomSliders[0] = addSlider(
                "screen.zazoomlenie.default_screen_zoom", right, screenY, controlWidth, rightResetX,
                settings.defaultScreenZoom, defaults.defaultScreenZoom,
                1.0, 25.0, 0.1, 1, value -> {
                    settings.defaultScreenZoom = value;
                    if (settings.maxScreenZoom < value) {
                        screenZoomSliders[1].setSelectedValue(value);
                    }
                });
        screenY += ROW_HEIGHT;
        screenZoomSliders[1] = addSlider(
                "screen.zazoomlenie.max_screen_zoom", right, screenY, controlWidth, rightResetX,
                settings.maxScreenZoom, defaults.maxScreenZoom,
                5.0, 25.0, 0.1, 1, value -> {
                    settings.maxScreenZoom = value;
                    if (settings.defaultScreenZoom > value) {
                        screenZoomSliders[0].setSelectedValue(value);
                    }
                });
        screenY += ROW_HEIGHT;
        addToggle("screen.zazoomlenie.screen_zoom_animation_enabled", right, screenY, controlWidth, rightResetX,
                () -> settings.screenZoomAnimationEnabled, defaults.screenZoomAnimationEnabled,
                value -> settings.screenZoomAnimationEnabled = value);
        screenY += ROW_HEIGHT;
        addSlider("screen.zazoomlenie.screen_transition_speed", right, screenY, controlWidth, rightResetX,
                settings.screenTransitionSpeed, defaults.screenTransitionSpeed,
                Double.MIN_VALUE, 5.0, 0.0, 2, value -> settings.screenTransitionSpeed = value);

        int contentHeight = contentWidgets.stream()
                .mapToInt(widget -> widget.getY() + widget.getHeight())
                .max()
                .orElse(headingY) - headingY;
        int viewportHeight = Math.max(60, height - 26 - headingY - 12);
        WidgetLayout content = new WidgetLayout(contentWidgets, left, headingY, layoutWidth, contentHeight);
        ScrollableLayout scrollArea = new ScrollableLayout(minecraft, content, viewportHeight);
        scrollArea.setMinWidth(layoutWidth);
        scrollArea.arrangeElements();
        scrollArea.setPosition((width - scrollArea.getWidth()) / 2, headingY);
        scrollArea.visitWidgets(this::addRenderableWidget);
        scrollArea.allowTabNavigationInside(false);

        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose())
                .bounds(width / 2 - 100, height - 26, 200, 20)
                .build());
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (waitingForKeyMapping == null) {
            return super.keyPressed(event);
        }

        if (event.isEscape()) {
            setKeyBinding(waitingForKeyMapping, InputConstants.UNKNOWN);
            return true;
        }

        InputConstants.Key key = InputConstants.getKey(event);
        if (!key.equals(InputConstants.UNKNOWN)) {
            setKeyBinding(waitingForKeyMapping, key);
        }
        return true;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (waitingForKeyMapping == null) {
            return super.mouseClicked(event, doubleClick);
        }

        setKeyBinding(waitingForKeyMapping, InputConstants.Type.MOUSE.getOrCreate(event.button()));
        return true;
    }

    @Override
    public void onClose() {
        ZaZOOMlenie.SETTINGS.save();
        minecraft.setScreenAndShow(parent);
    }

    private void addKeyBindingRow(KeyMapping keyMapping, int x, int y, int width) {
        int labelWidth = Math.min(128, width / 3);
        int keyButtonWidth = width - labelWidth - RESET_BUTTON_WIDTH - 2 * ROW_GAP;
        int keyButtonX = x + labelWidth + ROW_GAP;
        int resetX = keyButtonX + keyButtonWidth + ROW_GAP;
        addContentWidget(new StringWidget(
                x, y, labelWidth, 20, Component.translatable(keyMapping.getName()), font
        ));

        Button keyButton = Button.builder(keyBindingMessage(keyMapping), pressed -> {
                    waitingForKeyMapping = keyMapping;
                    updateKeyBindingRows();
                })
                .bounds(keyButtonX, y, keyButtonWidth, 20)
                .tooltip(Tooltip.create(Component.translatable("screen.zazoomlenie.keybind.tooltip")))
                .build();
        addContentWidget(keyButton);
        Button resetButton = addResetButton(
                resetX, y,
                () -> setKeyBinding(keyMapping, keyMapping.getDefaultKey()),
                !keyMapping.isDefault()
        );
        keyBindingRows.add(new KeyBindingRow(keyMapping, keyButton, resetButton));
    }

    private void setKeyBinding(KeyMapping keyMapping, InputConstants.Key key) {
        keyMapping.setKey(key);
        KeyMapping.resetMapping();
        minecraft.options.save();
        waitingForKeyMapping = null;
        updateKeyBindingRows();
    }

    private void updateKeyBindingRows() {
        for (KeyBindingRow row : keyBindingRows) {
            row.keyButton.setMessage(keyBindingMessage(row.keyMapping));
            row.resetButton.active = !row.keyMapping.isDefault();
        }
    }

    private Component keyBindingMessage(KeyMapping keyMapping) {
        return waitingForKeyMapping == keyMapping
                ? Component.translatable("screen.zazoomlenie.keybind.waiting")
                : KeyMappingHelper.getBoundKeyOf(keyMapping).getDisplayName();
    }

    private void addSectionHeading(String translationKey, int x, int y, int width) {
        addContentWidget(new StringWidget(
                x, y, width, SECTION_HEIGHT, Component.translatable(translationKey), font
        ));
    }

    private NumberSlider addSlider(
            String labelKey,
            int x,
            int y,
            int controlWidth,
            int resetX,
            double current,
            double defaultValue,
            double minimum,
            double maximum,
            double step,
            int decimals,
            DoubleConsumer onChange
    ) {
        DoubleFunction<Component> message = value -> Component.translatable(
                labelKey, formatSliderValue(value, decimals)
        );
        NumberSlider slider = new NumberSlider(
                x, y, controlWidth, 20,
                current, defaultValue, minimum, maximum, step, message, onChange
        );
        slider.setTooltip(settingTooltip(labelKey));
        addContentWidget(slider);
        Button resetButton = addResetButton(
                resetX, y, () -> slider.setSelectedValue(defaultValue),
                !isDefault(current, defaultValue)
        );
        slider.setResetButton(resetButton);
        return slider;
    }

    private void addToggle(
            String labelKey,
            int x,
            int y,
            int controlWidth,
            int resetX,
            BooleanSupplier value,
            boolean defaultValue,
            Consumer<Boolean> onChange
    ) {
        boolean current = value.getAsBoolean();
        Button[] resetButtonRef = new Button[1];
        Button button = Button.builder(toggleMessage(labelKey, current), pressed -> {
            boolean next = !value.getAsBoolean();
            onChange.accept(next);
            pressed.setMessage(toggleMessage(labelKey, next));
            resetButtonRef[0].active = next != defaultValue;
        }).bounds(x, y, controlWidth, 20)
                .tooltip(settingTooltip(labelKey))
                .build();
        addContentWidget(button);
        resetButtonRef[0] = addResetButton(resetX, y, () -> {
            onChange.accept(defaultValue);
            button.setMessage(toggleMessage(labelKey, defaultValue));
        }, current != defaultValue);
    }

    private Button addResetButton(int x, int y, Runnable reset, boolean active) {
        Button button = Button.builder(Component.translatable("screen.zazoomlenie.reset"),
                        pressed -> {
                            reset.run();
                            pressed.active = false;
                        })
                .bounds(x, y, RESET_BUTTON_WIDTH, 20)
                .tooltip(Tooltip.create(Component.translatable("screen.zazoomlenie.reset.tooltip")))
                .build();
        button.active = active;
        addContentWidget(button);
        return button;
    }

    private void addContentWidget(AbstractWidget widget) {
        contentWidgets.add(widget);
    }

    private static Tooltip settingTooltip(String labelKey) {
        return Tooltip.create(Component.translatable(labelKey + ".tooltip"));
    }

    private static boolean isDefault(double value, double defaultValue) {
        return Math.abs(value - defaultValue) < 1.0e-9;
    }

    private static String formatSliderValue(double value, int decimals) {
        String format = value > 0.0 && value < 0.01
                ? "%.2e"
                : "%." + decimals + "f";
        return String.format(Locale.ROOT, format, value);
    }

    private static Component toggleMessage(String labelKey, boolean enabled) {
        return Component.translatable(
                labelKey,
                Component.translatable(enabled ? "options.on" : "options.off")
        );
    }

    private static final class NumberSlider extends AbstractSliderButton {
        private final double minimum;
        private final double maximum;
        private final double defaultValue;
        private final double step;
        private final DoubleFunction<Component> message;
        private final DoubleConsumer onChange;
        private Button resetButton;

        private NumberSlider(
                int x,
                int y,
                int width,
                int height,
                double current,
                double defaultValue,
                double minimum,
                double maximum,
                double step,
                DoubleFunction<Component> message,
                DoubleConsumer onChange
        ) {
            super(x, y, width, height, Component.empty(), (current - minimum) / (maximum - minimum));
            this.defaultValue = defaultValue;
            this.minimum = minimum;
            this.maximum = maximum;
            this.step = step;
            this.message = message;
            this.onChange = onChange;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(message.apply(selectedValue()));
        }

        @Override
        protected void applyValue() {
            double next = selectedValue();
            value = (next - minimum) / (maximum - minimum);
            onChange.accept(next);
            if (resetButton != null) {
                resetButton.active = !isDefault(next, defaultValue);
            }
        }

        private double selectedValue() {
            double raw = minimum + value * (maximum - minimum);
            double stepped = step > 0.0
                    ? minimum + Math.round((raw - minimum) / step) * step
                    : raw;
            return Math.max(minimum, Math.min(maximum, stepped));
        }

        private void setSelectedValue(double selected) {
            value = (Math.max(minimum, Math.min(maximum, selected)) - minimum) / (maximum - minimum);
            applyValue();
            updateMessage();
        }

        private void setResetButton(Button resetButton) {
            this.resetButton = resetButton;
        }
    }

    private static final class KeyBindingRow {
        private final KeyMapping keyMapping;
        private final Button keyButton;
        private final Button resetButton;

        private KeyBindingRow(KeyMapping keyMapping, Button keyButton, Button resetButton) {
            this.keyMapping = keyMapping;
            this.keyButton = keyButton;
            this.resetButton = resetButton;
        }
    }

    private static final class WidgetLayout implements Layout {
        private final List<AbstractWidget> widgets;
        private final int width;
        private final int height;
        private int x;
        private int y;

        private WidgetLayout(List<AbstractWidget> widgets, int x, int y, int width, int height) {
            this.widgets = new ArrayList<>(widgets);
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        @Override
        public void visitChildren(Consumer<LayoutElement> visitor) {
            widgets.forEach(visitor);
        }

        @Override
        public void visitWidgets(Consumer<AbstractWidget> visitor) {
            widgets.forEach(visitor);
        }

        @Override
        public void removeChildren() {
            widgets.clear();
        }

        @Override
        public void setX(int x) {
            int offset = x - this.x;
            widgets.forEach(widget -> widget.setX(widget.getX() + offset));
            this.x = x;
        }

        @Override
        public void setY(int y) {
            int offset = y - this.y;
            widgets.forEach(widget -> widget.setY(widget.getY() + offset));
            this.y = y;
        }

        @Override
        public int getX() {
            return x;
        }

        @Override
        public int getY() {
            return y;
        }

        @Override
        public int getWidth() {
            return width;
        }

        @Override
        public int getHeight() {
            return height;
        }
    }
}
