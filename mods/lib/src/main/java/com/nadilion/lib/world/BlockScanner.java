package com.nadilion.lib.world;

import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;

public final class BlockScanner {
    private BlockScanner() {}

    // Scan only loaded chunks and skip whole sections whose palettes lack any matching state.
    public static void forEach(Level level, BlockPos origin, int radius, Predicate<BlockState> matches,
            Consumer<BlockPos> result) {
        if (radius < 0) {
            throw new IllegalArgumentException("Negative scan radius");
        }
        for (int cx = (origin.getX() - radius) >> 4; cx <= (origin.getX() + radius) >> 4; cx++) {
            for (int cz = (origin.getZ() - radius) >> 4; cz <= (origin.getZ() + radius) >> 4; cz++) {
                var chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) {
                    continue;
                }
                int bottom = Math.max(level.getMinSectionY(), (origin.getY() - radius) >> 4);
                int top = Math.min(level.getMaxSectionY(), (origin.getY() + radius) >> 4);
                for (int cy = bottom; cy <= top; cy++) {
                    LevelChunkSection section = chunk.getSection(level.getSectionIndexFromSectionY(cy));
                    if (!section.hasOnlyAir() && section.maybeHas(matches)) {
                        scanSection(section, cx << 4, cy << 4, cz << 4, origin, radius, matches, result);
                    }
                }
            }
        }
    }

    private static void scanSection(LevelChunkSection section, int x0, int y0, int z0, BlockPos origin,
            int radius, Predicate<BlockState> matches, Consumer<BlockPos> result) {
        for (int y = 0; y < 16; y++) {
            int dy = y0 + y - origin.getY();
            for (int z = 0; z < 16; z++) {
                int dz = z0 + z - origin.getZ();
                long limit = (long) radius * radius - (long) dy * dy - (long) dz * dz;
                if (limit < 0) {
                    continue;
                }
                for (int x = 0; x < 16; x++) {
                    int dx = x0 + x - origin.getX();
                    if ((long) dx * dx <= limit && matches.test(section.getBlockState(x, y, z))) {
                        result.accept(new BlockPos(x0 + x, y0 + y, z0 + z));
                    }
                }
            }
        }
    }
}
