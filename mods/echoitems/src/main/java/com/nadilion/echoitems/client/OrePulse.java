package com.nadilion.echoitems.client;

import com.nadilion.echoitems.EchoTunerItem.Pulse;
import com.nadilion.lib.world.BlockScanner;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

final class OrePulse {
    private static final int RADIUS = 64;
    private static final int FADE_IN = 20;
    private static final int HOLD = 60;
    private static final int FADE_OUT = 60;
    private static final int DURATION = FADE_IN + HOLD + FADE_OUT;
    private static final int CENTER_ALPHA = 115;
    private static final int EDGE_ALPHA = 10;

    record Highlight(BlockPos pos, float alpha) {}

    private static OrePulse active;
    private final ClientLevel level;
    private final Predicate<BlockState> matches;
    private final List<Highlight> highlights;
    private List<Highlight> snapshot;
    private int remaining = DURATION;

    static void register() {
        ClientPlayNetworking.registerGlobalReceiver(Pulse.TYPE, (pulse, context) ->
                active = new OrePulse(context.client().level, pulse));
        HudElementRegistry.attachElementBefore(VanillaHudElements.CROSSHAIR, Pulse.TYPE.id(), (graphics, delta) -> {
            Minecraft client = Minecraft.getInstance();
            if (active != null && active.level == client.level && active.remaining > 0) {
                float elapsed = DURATION - active.remaining + delta.getGameTimeDeltaPartialTick(false);
                OreHighlights.draw(graphics, client.gameRenderer.mainCamera(), active.snapshot, fade(elapsed));
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (active != null) {
                if (client.level != active.level || active.remaining == 0 || active.highlights.isEmpty()) {
                    active = null;
                } else if (!client.isPaused()) {
                    active.tick();
                }
            }
        });
    }

    private OrePulse(ClientLevel level, Pulse pulse) {
        this.level = level;
        matches = pulse.matches();
        highlights = scan(level, pulse.origin(), matches);
        snapshot = List.copyOf(highlights);
    }

    private void tick() {
        remaining--;
        // Keep queued HUD frames immutable and reuse their list until an ore disappears.
        if (highlights.removeIf(ore -> !matches.test(level.getBlockState(ore.pos())))) {
            snapshot = List.copyOf(highlights);
        }
    }

    static float fade(float elapsed) {
        float t = elapsed < FADE_IN ? elapsed / FADE_IN : (DURATION - elapsed) / FADE_OUT;
        t = Math.clamp(t, 0F, 1F);
        return t * t * (3 - 2 * t);
    }

    static List<Highlight> scan(Level level, BlockPos origin, Predicate<BlockState> matches) {
        List<Highlight> result = new ArrayList<>();
        BlockScanner.forEach(level, origin, RADIUS, matches, pos -> {
            float distance = (float) Math.sqrt(pos.distSqr(origin));
            float alpha = CENTER_ALPHA + (EDGE_ALPHA - CENTER_ALPHA) * distance / RADIUS;
            result.add(new Highlight(pos, alpha));
        });
        return result;
    }
}
