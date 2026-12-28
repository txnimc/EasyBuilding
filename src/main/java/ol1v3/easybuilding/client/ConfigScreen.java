package ol1v3.easybuilding.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import ol1v3.easybuilding.legacy.GuiGraphics;
import toni.lib.config.ConfigBase;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Easy Building's settings, opened from Mod Menu (Fabric) or the mods list (Forge). Two columns of buttons,
 * saved to config/easy_building-client.toml when the screen closes.
 */
public final class ConfigScreen extends Screen {
    private static final int BUTTON_WIDTH = 150, ROW = 22;
    private final Screen parent;
    /** These versions' widgets carry no tooltips of their own: the screen draws the one under the mouse. */
    private final Map<AbstractWidget, Component> tooltips = new LinkedHashMap<>();

    public ConfigScreen(Screen parent) {
        super(Component.literal("Easy Building"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        tooltips.clear();
        EasyBuildingConfig config = EasyBuildingConfig.get();
        List<AbstractWidget> widgets = new ArrayList<>();
        widgets.add(toggle(config.accuratePlacement, "Accurate Placement", "Hold the use key and place a block at every new spot the crosshair reaches."));
        widgets.add(toggle(config.reachAround, "Reach-Around", "Place a block past the edge of the block you stand on."));
        widgets.add(toggle(config.tools, "Accurate: Tools", "Axes, shovels, hoes and flint and steel."));
        widgets.add(toggle(config.upwards, "Reach Upwards", "Also past the edge of a ceiling right above your head."));
        widgets.add(toggle(config.buckets, "Accurate: Buckets", "Buckets."));
        widgets.add(cycle(config.minPitch.get(), Arrays.asList(20, 25, 30, 35, 40, 45, 50, 55, 60, 65, 70),
            v -> Component.literal("Reach Pitch: " + v + "°"), config.minPitch::set,
            "How far down you look before reach-around takes over."));
        widgets.add(toggle(config.armorStands, "Accurate: Armor Stands", "Armor stands."));
        widgets.add(toggle(config.outline, "Block Outline", "Outline the spot a reach-around block will go."));
        widgets.add(toggle(config.itemFrames, "Accurate: Item Frames", "Item frames and paintings."));
        widgets.add(cycle(config.crosshair.get(), Arrays.asList(EasyBuildingConfig.IndicatorStyle.values()),
            v -> Component.literal("Crosshair: " + switch (v) {
                case DEFAULT -> "Default";
                case QUARK -> "Quark";
                case CUSTOM -> "Custom";
                case OFF -> "Off";
            }), config.crosshair::set, "The mark around the crosshair while reach-around is possible."));
        widgets.add(toggle(config.spawnEggs, "Accurate: Spawn Eggs", "Spawn eggs."));
        EditBox custom = new EditBox(font, 0, 0, BUTTON_WIDTH, 20, Component.literal("Custom Indicator"));
        custom.setValue(config.customIndicator.get());
        custom.setResponder(config.customIndicator::set);
        tooltips.put(custom, Component.literal("The crosshair mark for the Custom style."));
        widgets.add(custom);
        widgets.add(toggle(config.toggleMessage, "Toggle Message", "A message above the hotbar when a toggle key is pressed."));
        widgets.add(toggle(config.withQuark, "With Quark", "Keep this reach-around on when Quark (which has its own) is installed."));
        widgets.add(toggle(config.fastBreaking, "Fast Breaking", "No pause between breaking one block and the next. Some servers count this as cheating."));

        int left = width / 2 - BUTTON_WIDTH - 5, top = 28;
        for (int i = 0; i < widgets.size(); i++) {
            AbstractWidget widget = widgets.get(i);
            widget.x = left + (i % 2) * (BUTTON_WIDTH + 10);
            widget.y = top + (i / 2) * ROW;
            add(widget);
        }
        add(new Button(width / 2 - 100, Math.min(height - 26, top + (widgets.size() + 1) / 2 * ROW + 6), 200, 20,
            Component.translatable("gui.done"), b -> onClose()));
    }

    private void add(AbstractWidget widget) {
        //? if >=1.17 {
        addRenderableWidget(widget);
        //?} else {
        /*addButton(widget);
        *///?}
    }

    @Override
    public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        renderBackground(pose);
        super.render(pose, mouseX, mouseY, partialTick);
        new GuiGraphics(pose).drawCenteredString(font, title, width / 2, 12, 0xFFFFFF);
        tooltips.forEach((widget, text) -> {
            if (widget.isMouseOver(mouseX, mouseY)) renderTooltip(pose, font.split(text, 170), mouseX, mouseY);
        });
    }

    @Override
    public void onClose() {
        EasyBuildingConfig.get().save();
        Minecraft.getInstance().setScreen(parent);
    }

    private Button toggle(ConfigBase.ConfigBool option, String name, String tooltip) {
        return cycle(option.get(), Arrays.asList(true, false),
            on -> Component.literal(name + ": ").append(on ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF), option::set, tooltip);
    }

    private <T> Button cycle(T current, List<T> values, Function<T, Component> label, Consumer<T> set, String tooltip) {
        List<T> all = new ArrayList<>(values);
        if (!all.contains(current)) all.add(current);
        Button button = new Cycle<>(current, all, label, set);
        tooltips.put(button, Component.literal(tooltip));
        return button;
    }

    /** A button that goes through its values: click for the next, shift-click for the one before, or scroll (1.16.5 has no CycleButton). */
    private static final class Cycle<T> extends Button {
        private final List<T> values;
        private final Function<T, Component> label;
        private final Consumer<T> set;
        private int index;

        Cycle(T current, List<T> values, Function<T, Component> label, Consumer<T> set) {
            super(0, 0, BUTTON_WIDTH, 20, label.apply(current), b -> { });
            this.values = values;
            this.label = label;
            this.set = set;
            index = values.indexOf(current);
        }

        @Override
        public void onPress() {
            step(Screen.hasShiftDown() ? -1 : 1);
        }

        @Override
        public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
            if (!isMouseOver(mouseX, mouseY) || delta == 0) return false;
            step(delta > 0 ? -1 : 1);
            return true;
        }

        private void step(int by) {
            index = Mth.positiveModulo(index + by, values.size());
            set.accept(values.get(index));
            setMessage(label.apply(values.get(index)));
        }
    }
}
