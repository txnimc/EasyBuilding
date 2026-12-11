package ol1v3.easybuilding.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import toni.lib.config.ConfigBase;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Easy Building's settings, opened from Mod Menu (Fabric) or the mods list (NeoForge, Forge). Two columns of buttons,
 * saved to config/easy_building-client.toml when the screen closes.
 */
public final class ConfigScreen extends Screen {
    private static final int BUTTON_WIDTH = 150, ROW = 22;
    private final Screen parent;

    public ConfigScreen(Screen parent) {
        super(Component.literal("Easy Building"));
        this.parent = parent;
    }

    @Override
    protected void init() {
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
        custom.setTooltip(Tooltip.create(Component.literal("The crosshair mark for the Custom style.")));
        widgets.add(custom);
        widgets.add(toggle(config.toggleMessage, "Toggle Message", "A message above the hotbar when a toggle key is pressed."));
        widgets.add(toggle(config.withQuark, "With Quark", "Keep this reach-around on when Quark (which has its own) is installed."));
        widgets.add(toggle(config.fastBreaking, "Fast Breaking", "No pause between breaking one block and the next. Some servers count this as cheating."));

        int left = width / 2 - BUTTON_WIDTH - 5, top = 28;
        for (int i = 0; i < widgets.size(); i++) {
            AbstractWidget widget = widgets.get(i);
            widget.setX(left + (i % 2) * (BUTTON_WIDTH + 10));
            widget.setY(top + (i / 2) * ROW);
            addRenderableWidget(widget);
        }
        addRenderableWidget(new StringWidget(width / 2 - font.width(title) / 2, 12, font.width(title), 9, title, font));
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
            .bounds(width / 2 - 100, Math.min(height - 26, top + (widgets.size() + 1) / 2 * ROW + 6), 200, 20).build());
    }

    //? if <1.20.2 {
    /*@Override
    public void render(net.minecraft.client.gui.GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
    *///?}

    @Override
    public void onClose() {
        EasyBuildingConfig.get().save();
        //? if >=26.3 {
        Minecraft.getInstance().gui.setScreen(parent);
        //?} else {
        /*Minecraft.getInstance().setScreen(parent);
        *///?}
    }

    private static CycleButton<Boolean> toggle(ConfigBase.ConfigBool option, String name, String tooltip) {
        CycleButton<Boolean> button = CycleButton.onOffBuilder(option.get())
            .create(0, 0, BUTTON_WIDTH, 20, Component.literal(name), (b, value) -> option.set(value));
        button.setTooltip(Tooltip.create(Component.literal(tooltip)));
        return button;
    }

    private static <T> CycleButton<T> cycle(T current, List<T> values, Function<T, Component> label, Consumer<T> set, String tooltip) {
        List<T> all = new ArrayList<>(values);
        if (!all.contains(current)) all.add(current);
        //? if >=26.1 {
        CycleButton<T> button = CycleButton.builder(label, current).withValues(all).displayOnlyValue()
            .create(0, 0, BUTTON_WIDTH, 20, Component.empty(), (b, value) -> set.accept(value));
        //?} else {
        /*CycleButton<T> button = CycleButton.builder(label).withValues(all).withInitialValue(current).displayOnlyValue()
            .create(0, 0, BUTTON_WIDTH, 20, Component.empty(), (b, value) -> set.accept(value));
        *///?}
        button.setTooltip(Tooltip.create(Component.literal(tooltip)));
        return button;
    }
}
