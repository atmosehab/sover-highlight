package com.sover.highlight;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;

/** Recomputed once per tick, so rendering only does a cheap map lookup. */
public final class Highlighter {
    private static final Map<Entity, Integer> ACTIVE = new HashMap<>();

    public static void tick(Minecraft mc) {
        ACTIVE.clear();
        Config cfg = Config.INSTANCE;
        if (!cfg.enabled || cfg.players.isEmpty() || mc.level == null || mc.player == null) return;
        for (Player p : mc.level.players()) {
            if (p == mc.player || p.isInvisible()) continue;
            Integer color = cfg.players.get(Config.key(p.getGameProfile().name()));
            // line of sight check: never reveal players behind walls
            if (color != null && mc.player.hasLineOfSight(p)) ACTIVE.put(p, color);
        }
    }

    public static Integer colorOf(Entity e) {
        return ACTIVE.isEmpty() ? null : ACTIVE.get(e);
    }
}
