package com.haskellfam.client;

import com.haskellfam.item.EchoTunerItem.Pulse;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;

final class OrePulse {
    private static final int RADIUS = 64;
    private static final int DURATION = 100;
    private static OrePulse active;
    private final ClientLevel level;
    private final Predicate<BlockState> matches;
    private final List<BlockPos> positions;
    private int remaining = DURATION;

    static void register() {
        ClientPlayNetworking.registerGlobalReceiver(Pulse.TYPE, (pulse, context) ->
                active = new OrePulse(context.client().level, pulse));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (active != null) {
                if (client.level != active.level || active.remaining == 0 || active.positions.isEmpty()) {
                    active = null;
                } else if (!client.isPaused()) {
                    active.draw(client);
                }
            }
        });
    }

    private OrePulse(ClientLevel level, Pulse pulse) {
        this.level = level;
        matches = pulse.matches();
        positions = scan(level, pulse.origin(), matches);
    }

    private void draw(Minecraft client) {
        int alpha = Math.min(220, remaining * 11);
        remaining--;
        var style = GizmoStyle.strokeAndFill(alpha << 24 | 0x63FFF9, 2.0F, (alpha / 5) << 24 | 0x04EBFF);
        positions.removeIf(pos -> !matches.test(level.getBlockState(pos)));
        try (var ignored = client.collectPerTickGizmos()) {
            for (BlockPos pos : positions) {
                Gizmos.cuboid(pos, style).setAlwaysOnTop();
            }
        }
    }

    // Scan only loaded chunks and skip whole sections whose palettes lack the tuned ore.
    static List<BlockPos> scan(Level level, BlockPos origin, Predicate<BlockState> matches) {
        List<BlockPos> result = new ArrayList<>();
        for (int cx = (origin.getX() - RADIUS) >> 4; cx <= (origin.getX() + RADIUS) >> 4; cx++) {
            for (int cz = (origin.getZ() - RADIUS) >> 4; cz <= (origin.getZ() + RADIUS) >> 4; cz++) {
                var chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) {
                    continue;
                }
                int bottom = Math.max(level.getMinSectionY(), (origin.getY() - RADIUS) >> 4);
                int top = Math.min(level.getMaxSectionY(), (origin.getY() + RADIUS) >> 4);
                for (int cy = bottom; cy <= top; cy++) {
                    LevelChunkSection section = chunk.getSection(level.getSectionIndexFromSectionY(cy));
                    if (!section.hasOnlyAir() && section.maybeHas(matches)) {
                        scanSection(section, cx << 4, cy << 4, cz << 4, origin, matches, result);
                    }
                }
            }
        }
        return result;
    }

    private static void scanSection(LevelChunkSection section, int x0, int y0, int z0, BlockPos origin,
            Predicate<BlockState> matches, List<BlockPos> result) {
        for (int y = 0; y < 16; y++) {
            int dy = y0 + y - origin.getY();
            for (int z = 0; z < 16; z++) {
                int dz = z0 + z - origin.getZ();
                int limit = RADIUS * RADIUS - dy * dy - dz * dz;
                if (limit < 0) {
                    continue;
                }
                for (int x = 0; x < 16; x++) {
                    int dx = x0 + x - origin.getX();
                    if (dx * dx <= limit && (dx != 0 || dy != 0 || dz != 0)
                            && matches.test(section.getBlockState(x, y, z))) {
                        result.add(new BlockPos(x0 + x, y0 + y, z0 + z));
                    }
                }
            }
        }
    }
}
