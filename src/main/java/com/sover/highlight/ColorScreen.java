package com.sover.highlight;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ColorScreen extends Screen {
    private static final int[] PRESETS = {
            0xFF3030, 0xFF8C00, 0xFFD700, 0x40FF40, 0x00FFFF,
            0x3070FF, 0xA040FF, 0xFF50C0, 0xFFFFFF, 0x808080};
    private final Screen parent;
    private final String player;
    private int color;

    public ColorScreen(Screen parent, String player) {
        super(Component.literal("Color: " + player));
        this.parent = parent;
        this.player = player;
        this.color = Config.INSTANCE.players.getOrDefault(Config.key(player), 0xFFD700);
    }

    @Override
    protected void init() {
        int left = width / 2 - 100;
        for (int i = 0; i < PRESETS.length; i++) {
            int preset = PRESETS[i];
            addRenderableWidget(Button.builder(
                    Component.literal("\u2588\u2588").withStyle(s -> s.withColor(preset)),
                    b -> { color = preset; rebuildWidgets(); })
                    .bounds(left + (i % 5) * 40, 52 + (i / 5) * 22, 38, 20).build());
        }
        addRenderableWidget(new Channel(left, 100, "Red", 16));
        addRenderableWidget(new Channel(left, 122, "Green", 8));
        addRenderableWidget(new Channel(left, 144, "Blue", 0));
        addRenderableWidget(Button.builder(Component.literal("Save"), b -> {
            Config.INSTANCE.players.put(Config.key(player), color);
            Config.INSTANCE.save();
            onClose();
        }).bounds(left, 172, 98, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Cancel"), b -> onClose())
                .bounds(left + 102, 172, 98, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, 10, 0xFFFFFFFF);
        g.fill(width / 2 - 100, 24, width / 2 + 100, 46, 0xFF000000 | color);
        g.drawCenteredString(font, String.format("#%06X", color), width / 2, 198, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    private class Channel extends AbstractSliderButton {
        private final String label;
        private final int shift;

        Channel(int x, int y, String label, int shift) {
            super(x, y, 200, 20, Component.empty(), ((color >> shift) & 255) / 255.0);
            this.label = label;
            this.shift = shift;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal(label + ": " + Math.round(value * 255)));
        }

        @Override
        protected void applyValue() {
            color = (color & ~(255 << shift)) | ((int) Math.round(value * 255) << shift);
        }
    }
}
