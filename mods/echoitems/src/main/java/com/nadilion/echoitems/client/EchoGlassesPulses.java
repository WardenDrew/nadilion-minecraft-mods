package com.nadilion.echoitems.client;

import com.nadilion.echoitems.NadilionEchoItems;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.phys.Vec3;

public final class EchoGlassesPulses {
    private static final int MAX_PULSES = 96;
    private static final int LIFETIME_MILLIS = 1450;
    private static final int SPRITE_SIZE = 64;
    private static final int NEAR_RING_SIZE = 66;
    private static final int FAR_RING_SIZE = 26;
    private static final Identifier RING_TEXTURE =
            Identifier.fromNamespaceAndPath("ndln_echoitems", "textures/gui/echo_ring.png");
    private static final Deque<Pulse> pulses = new ArrayDeque<>();
    private static ClientLevel pulseLevel;

    private EchoGlassesPulses() {
    }

    public static void onSound(SoundInstance sound) {
        float volume = sound.getVolume();
        if (sound.isRelative() || volume <= 0) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || !NadilionEchoItems.isWearingEchoGlasses(player)) {
            return;
        }

        Vec3 origin = new Vec3(sound.getX(), sound.getY(), sound.getZ());
        if (player.getEyePosition().distanceToSqr(origin) <= NadilionEchoItems.HEARING_RADIUS * NadilionEchoItems.HEARING_RADIUS) {
            minecraft.execute(() -> {
                if (minecraft.player != player || !NadilionEchoItems.isWearingEchoGlasses(player)) {
                    return;
                }
                updateLevel(minecraft.level);
                if (pulses.size() == MAX_PULSES) {
                    pulses.removeFirst();
                }
                pulses.addLast(new Pulse(origin, Util.getMillis(), Math.min(volume, 1.0F)));
            });
        }
    }

    public static void draw(Minecraft minecraft, GuiGraphicsExtractor graphics) {
        updateLevel(minecraft.level);
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.getCameraEntity() != player || !NadilionEchoItems.isWearingEchoGlasses(player)) {
            pulses.clear();
            return;
        }

        long now = Util.getMillis();
        while (!pulses.isEmpty() && now - pulses.getFirst().time() >= LIFETIME_MILLIS) {
            pulses.removeFirst();
        }
        if (pulses.isEmpty()) {
            return;
        }

        Camera camera = minecraft.gameRenderer.mainCamera();
        Vec3 forward = new Vec3(camera.forwardVector());
        for (Pulse pulse : pulses) {
            Vec3 offset = pulse.origin().subtract(camera.position());
            if (offset.dot(forward) <= Camera.PROJECTION_Z_NEAR) {
                continue;
            }
            Vec3 projected = minecraft.gameRenderer.projectPointToScreen(pulse.origin());
            if (Math.abs(projected.x) > 1 || Math.abs(projected.y) > 1) {
                continue;
            }

            long age = now - pulse.time();
            float progress = (float) age / LIFETIME_MILLIS;
            double distanceFraction = Math.min(1.0, offset.length() / NadilionEchoItems.HEARING_RADIUS);
            double maximumSize = NEAR_RING_SIZE - distanceFraction * (NEAR_RING_SIZE - FAR_RING_SIZE);
            int size = 1 + (int) (progress * (maximumSize - 1));
            int x = (int) ((projected.x + 1) * graphics.guiWidth() / 2);
            int y = (int) ((1 - projected.y) * graphics.guiHeight() / 2);
            int alpha = (int) (255 * pulse.volume() * (1.0F - progress * progress));
            if (size < 5) {
                int radius = size <= 2 ? 0 : 1;
                graphics.fill(x - radius, y - radius, x + radius + 1, y + radius + 1, (alpha << 24) | 0xBFFFF9);
            } else {
                graphics.blit(RenderPipelines.GUI_TEXTURED, RING_TEXTURE, x - size / 2, y - size / 2,
                        0, 0, size, size, SPRITE_SIZE, SPRITE_SIZE, SPRITE_SIZE, SPRITE_SIZE, (alpha << 24) | 0xFFFFFF);
            }
        }
    }

    private static void updateLevel(ClientLevel level) {
        if (pulseLevel != level) {
            pulses.clear();
            pulseLevel = level;
        }
    }

    private record Pulse(Vec3 origin, long time, float volume) {
    }
}
