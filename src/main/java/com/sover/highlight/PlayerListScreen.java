package com.sover.highlight;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class PlayerListScreen extends Screen {
    private final Screen parent;
    private int page;
    private String typed = "";

    public PlayerListScreen(Screen parent) {
        super(Component.literal("Sover Highlight"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        Config cfg = Config.INSTANCE;
        int left = width / 2 - 155;

        // saved players first, then everyone else who is online
        Map<String, String> online = new TreeMap<>();
        if (minecraft.getConnection() != null) {
            String self = minecraft.getUser().getName();
            for (PlayerInfo info : minecraft.getConnection().getOnlinePlayers()) {
                String n = info.getProfile().name();
                if (!n.equalsIgnoreCase(self)) online.put(Config.key(n), n);
            }
        }
        List<String> names = new ArrayList<>();
        for (String saved : cfg.players.keySet()) names.add(online.getOrDefault(saved, saved));
        online.forEach((k, n) -> { if (!cfg.players.containsKey(k)) names.add(n); });

        EditBox box = new EditBox(font, left, 28, 200, 20, Component.literal("Player name"));
        box.setMaxLength(16);
        box.setHint(Component.literal("Player name..."));
        box.setValue(typed);
        box.setResponder(s -> typed = s);
        addRenderableWidget(box);
        addRenderableWidget(Button.builder(Component.literal("Add"), b -> {
            String n = typed.trim();
            if (n.matches("[A-Za-z0-9_.]{1,16}")) {
                typed = "";
                minecraft.setScreen(new ColorScreen(this, n));
            }
        }).bounds(left + 205, 28, 105, 20).build());

        int perPage = Math.max(1, (height - 110) / 22);
        int pages = Math.max(1, (names.size() + perPage - 1) / perPage);
        page = Math.min(page, pages - 1);
        for (int i = page * perPage, y = 54; i < Math.min(names.size(), (page + 1) * perPage); i++, y += 22) {
            String name = names.get(i);
            Integer color = cfg.players.get(Config.key(name));
            Component label = color == null
                    ? Component.literal(name)
                    : Component.literal("\u25A0 " + name).withStyle(s -> s.withColor(color));
            addRenderableWidget(Button.builder(label, b -> minecraft.setScreen(new ColorScreen(this, name)))
                    .bounds(left, y, 250, 20).build());
            if (color != null) {
                addRenderableWidget(Button.builder(Component.literal("Remove"), b -> {
                    cfg.players.remove(Config.key(name));
                    cfg.save();
                    rebuildWidgets();
                }).bounds(left + 255, y, 55, 20).build());
            }
        }

        int bottom = height - 28;
        addRenderableWidget(Button.builder(Component.literal("<"), b -> { if (page > 0) page--; rebuildWidgets(); })
                .bounds(left, bottom, 30, 20).build());
        addRenderableWidget(Button.builder(Component.literal(">"), b -> { page++; rebuildWidgets(); })
                .bounds(left + 35, bottom, 30, 20).build());
        addRenderableWidget(Button.builder(Component.literal(cfg.enabled ? "Highlight: ON" : "Highlight: OFF"), b -> {
            cfg.enabled = !cfg.enabled;
            cfg.save();
            rebuildWidgets();
        }).bounds(left + 75, bottom, 120, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(left + 200, bottom, 110, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        g.drawCenteredString(font, title, width / 2, 10, 0xFFFFD45A);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
