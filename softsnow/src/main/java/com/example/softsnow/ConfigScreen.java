package com.example.softsnow;

import java.util.function.IntConsumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ConfigScreen extends Screen {
    private final Screen parent;

    public ConfigScreen(Screen parent) {
        super(Component.literal("Мягкий снег"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        Config c = Config.get();
        int x = width / 2 - 110, y = 40;
        slider(x, y, "Высота снега (8 = полблока)", 0, 8, c.amount, v -> c.amount = v);
        slider(x, y += 24, "Радиус вокруг игрока", 16, 64, c.radius, v -> c.radius = v);
        slider(x, y += 24, "Глубина следов", 1, 7, c.footprintDepth, v -> c.footprintDepth = v);
        toggle(x, y += 24, () -> "Следы: " + switch (c.footprints) {
            case OFF -> "выкл"; case PLAYERS -> "только игроки"; case ALL -> "все существа";
        }, () -> c.footprints = Config.Footprints.values()[(c.footprints.ordinal() + 1) % 3]);
        toggle(x, y += 24, () -> "Следы засыпает: " + switch (c.healing) {
            case OFF -> "нет"; case SLOW -> "медленно"; case FAST -> "быстро";
        }, () -> c.healing = Config.Healing.values()[(c.healing.ordinal() + 1) % 3]);
        toggle(x, y += 24, () -> "Где снег: " + (c.everywhere ? "везде" : "холодные биомы"),
                () -> c.everywhere = !c.everywhere);
        addRenderableWidget(Button.builder(Component.literal("Готово"), b -> onClose())
                .bounds(x, y + 32, 220, 20).build());
    }

    private void toggle(int x, int y, Supplier<String> label, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label.get()), b -> {
            action.run();
            b.setMessage(Component.literal(label.get()));
        }).bounds(x, y, 220, 20).build());
    }

    private void slider(int x, int y, String name, int min, int max, int value, IntConsumer setter) {
        addRenderableWidget(new AbstractSliderButton(x, y, 220, 20,
                Component.literal(name + ": " + value), (value - min) / (double) (max - min)) {
            private int current() { return min + (int) Math.round(this.value * (max - min)); }
            @Override protected void updateMessage() { setMessage(Component.literal(name + ": " + current())); }
            @Override protected void applyValue() { setter.accept(current()); }
        });
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(font, title, width / 2, 16, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        Config.save();
        minecraft.setScreen(parent);
    }
}
