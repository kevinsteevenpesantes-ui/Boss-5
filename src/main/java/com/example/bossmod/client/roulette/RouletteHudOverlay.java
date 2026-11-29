package com.example.bossmod.client.roulette;

import com.example.bossmod.BossMod;
import com.example.bossmod.network.ModRouletteNetworking;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

public final class RouletteHudOverlay {

    private static final int WHEEL_TEX_SIZE = 320;
    private static final int GUN_TEX_SIZE = 160;

    // Negro, Celeste, Naranja, Verde, Azul, Amarillo, Morado, Rosa
    private static final int[] SEGMENT_RGB = {
            0x181820,
            0x26D6FF,
            0xFF5A1A,
            0x24DF38,
            0x2246FF,
            0xFFE21C,
            0x8A2BE2,
            0xFF36C2
    };

    private static Identifier wheelTextureId = null;
    private static Identifier gunTextureId = null;
    private static boolean texturesInitialized = false;

    private RouletteHudOverlay() {
    }

    private static void ensureTexturesInitialized() {
        if (texturesInitialized) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.getTextureManager() == null) {
            return;
        }

        NativeImage wheelImage = createWheelNativeImage(WHEEL_TEX_SIZE);
        wheelTextureId = client.getTextureManager().registerDynamicTexture(
                BossMod.MOD_ID + "_roulette_wheel",
                new NativeImageBackedTexture(wheelImage)
        );

        NativeImage gunImage = createGunNativeImage(GUN_TEX_SIZE);
        gunTextureId = client.getTextureManager().registerDynamicTexture(
                BossMod.MOD_ID + "_roulette_gun",
                new NativeImageBackedTexture(gunImage)
        );

        texturesInitialized = true;
    }

    public static void render(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null) {
            return;
        }

        ensureTexturesInitialized();

        float deltaSec = tickCounter.getTickDelta(false) / 20.0F;
        RouletteClientState.update(deltaSec);

        TextRenderer textRenderer = client.textRenderer;
        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();

        renderAnnouncement(context, textRenderer);

        if (RouletteClientState.isVisible() && wheelTextureId != null && gunTextureId != null) {
            renderWheel(context, textRenderer, screenWidth, screenHeight);
        }
    }

    private static void renderAnnouncement(DrawContext context, TextRenderer textRenderer) {
        String msg = RouletteClientState.getAnnouncementText();
        if (msg == null || msg.isEmpty() || RouletteClientState.isAnnouncementHiddenByUser()) {
            return;
        }

        int x = 10;
        int y = 10;
        int textWidth = textRenderer.getWidth(msg);
        int boxWidth = textWidth + 16;
        int boxHeight = 22;

        context.fill(x, y, x + boxWidth, y + boxHeight, 0xCC121218);
        context.fill(x, y, x + boxWidth, y + 1, 0xFFFFC93C);
        context.fill(x, y + boxHeight - 1, x + boxWidth, y + boxHeight, 0xFFFFC93C);
        context.fill(x, y, x + 1, y + boxHeight, 0xFFFFC93C);
        context.fill(x + boxWidth - 1, y, x + boxWidth, y + boxHeight, 0xFFFFC93C);

        context.drawTextWithShadow(textRenderer, msg, x + 8, y + 7, 0xFFFFFFFF);
    }

    private static void renderWheel(DrawContext context, TextRenderer textRenderer, int screenWidth, int screenHeight) {
        int drawSize = Math.min(screenWidth, screenHeight) / 2;
        if (drawSize < 128) {
            drawSize = 128;
        }
        int cx = screenWidth / 2;
        int cy = screenHeight / 2 - 8;

        float angleDeg = RouletteClientState.getCurrentAngleDeg();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        // 1. Ruleta circular giratoria
        context.getMatrices().push();
        context.getMatrices().translate((float) cx, (float) cy, 0.0F);
        context.getMatrices().multiply(
                net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotationDegrees(angleDeg)
        );
        context.drawTexture(
                RenderLayer::getGuiTextured,
                wheelTextureId,
                -drawSize / 2,
                -drawSize / 2,
                0.0F,
                0.0F,
                drawSize,
                drawSize,
                drawSize,
                drawSize
        );
        context.getMatrices().pop();

        // 2. Bombillas doradas orbitando en el aro exterior
        int bulbOrbitR = (int) (drawSize * 0.455F);
        double timeSec = System.nanoTime() / 1_000_000_000.0;
        for (int i = 0; i < 16; i++) {
            double ang = (2.0 * Math.PI * i) / 16.0;
            int bx = cx + (int) Math.round(Math.cos(ang) * bulbOrbitR);
            int by = cy + (int) Math.round(Math.sin(ang) * bulbOrbitR);
            boolean lit = ((i + (int) (timeSec * 6.0)) % 2) == 0;
            int bulbColor = lit ? 0xFFFFF8B8 : 0xFFD49210;
            context.fill(bx - 2, by - 2, bx + 2, by + 2, 0xFF3A2204);
            context.fill(bx - 1, by - 1, bx + 2, by + 2, bulbColor);
        }

        // 3. Pistola detallada giratoria en el centro
        int gunDrawSize = Math.max(64, (int) (drawSize * 0.52F));
        context.getMatrices().push();
        context.getMatrices().translate((float) cx, (float) cy, 0.0F);
        context.getMatrices().multiply(
                net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotationDegrees(angleDeg)
        );
        context.drawTexture(
                RenderLayer::getGuiTextured,
                gunTextureId,
                -gunDrawSize / 2,
                -gunDrawSize / 2,
                0.0F,
                0.0F,
                gunDrawSize,
                gunDrawSize,
                gunDrawSize,
                gunDrawSize
        );
        context.getMatrices().pop();

        // 4. Resultado por encima de la barra de hambre/vida
        if (!RouletteClientState.isSpinning() && RouletteClientState.getResultIndex() >= 0) {
            String label = "Color: " + ModRouletteNetworking.getColorName(RouletteClientState.getResultIndex());
            int lw = textRenderer.getWidth(label);
            int ly = Math.min(cy + drawSize / 2 + 6, screenHeight - 62);
            context.fill(cx - lw / 2 - 8, ly - 2, cx + lw / 2 + 8, ly + 12, 0xDD101016);
            context.drawCenteredTextWithShadow(textRenderer, label, cx, ly, 0xFFFFE04A);
        }
    }

    private static NativeImage createWheelNativeImage(int size) {
        NativeImage img = new NativeImage(size, size, true);
        float center = size / 2.0F;
        float outerRimRadius = size * 0.485F;
        float innerRimRadius = size * 0.422F;
        float wheelRadius = size * 0.415F;
        float hubRadius = size * 0.048F;

        double[][] sparkles = {
                {0.62, -0.07, 4.5, 0.85},
                {0.42,  0.09, 2.5, 0.75},
                {0.78,  0.05, 2.0, 0.90},
                {0.55,  0.08, 4.0, 0.70}
        };

        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float dx = x + 0.5F - center;
                float dy = y + 0.5F - center;
                float dist = (float) Math.hypot(dx, dy);

                if (dist > outerRimRadius + 1.5F) {
                    img.setColor(x, y, 0x00000000);
                    continue;
                }

                if (dist > outerRimRadius) {
                    float alpha = Math.max(0.0F, 1.0F - (dist - outerRimRadius) / 1.5F);
                    img.setColor(x, y, abgr(alpha * 0.75F, 0xF5, 0xB8, 0x1C));
                    continue;
                }

                if (dist >= innerRimRadius) {
                    float t = (dist - innerRimRadius) / Math.max(0.001F, outerRimRadius - innerRimRadius);
                    float shine = 0.72F + 0.28F * (float) Math.sin(t * Math.PI);
                    int r = clampByte((int) (255 * shine));
                    int g = clampByte((int) (204 * shine));
                    int b = clampByte((int) (42 * shine));
                    img.setColor(x, y, abgr(1.0F, r, g, b));
                    continue;
                }

                if (dist > wheelRadius) {
                    img.setColor(x, y, abgr(1.0F, 0x14, 0x14, 0x1A));
                    continue;
                }

                double degFromTop = (Math.toDegrees(Math.atan2(dy, dx)) + 90.0 + 360.0) % 360.0;
                double sliceSpan = 360.0 / ModRouletteNetworking.SEGMENT_COUNT;
                int segIdx = (int) (degFromTop / sliceSpan) % ModRouletteNetworking.SEGMENT_COUNT;
                double localDeg = degFromTop - segIdx * sliceSpan;

                if (localDeg < 1.1 || localDeg > sliceSpan - 1.1) {
                    img.setColor(x, y, abgr(1.0F, 0x16, 0x16, 0x1E));
                    continue;
                }

                int rgb = SEGMENT_RGB[segIdx];
                int baseR = (rgb >> 16) & 0xFF;
                int baseG = (rgb >> 8) & 0xFF;
                int baseB = rgb & 0xFF;

                float normR = dist / wheelRadius;
                float edgeGlow = (float) Math.pow(Math.max(0.0F, (normR - 0.55F) / 0.45F), 1.6);
                float centerShade = 0.85F + 0.15F * normR;

                int r = clampByte((int) (baseR * centerShade + 65 * edgeGlow));
                int g = clampByte((int) (baseG * centerShade + 65 * edgeGlow));
                int b = clampByte((int) (baseB * centerShade + 65 * edgeGlow));

                double centerSliceDeg = segIdx * sliceSpan + sliceSpan * 0.5;
                double diffRad = Math.toRadians(localDeg - sliceSpan * 0.5);
                for (double[] sp : sparkles) {
                    float spR = (float) sp[0] * wheelRadius;
                    float spAngleOffset = (float) sp[1];
                    float spRadius = (float) sp[2] * (size / 320.0F);
                    float spStrength = (float) sp[3];

                    float sx = (float) Math.sin(diffRad + spAngleOffset) * spR;
                    float sy = -(float) Math.cos(diffRad + spAngleOffset) * spR;
                    double segRad = Math.toRadians(centerSliceDeg);
                    float rotX = (float) (sx * Math.cos(segRad) - sy * Math.sin(segRad));
                    float rotY = (float) (sx * Math.sin(segRad) + sy * Math.cos(segRad));

                    float dSpark = (float) Math.hypot(dx - rotX, dy - rotY);
                    if (dSpark < spRadius) {
                        float glow = (1.0F - dSpark / spRadius) * spStrength;
                        r = clampByte((int) (r + (255 - r) * glow));
                        g = clampByte((int) (g + (255 - g) * glow));
                        b = clampByte((int) (b + (255 - b) * glow));
                    }
                }

                if (dist <= hubRadius) {
                    float hubFactor = 1.0F - (dist / hubRadius) * 0.35F;
                    r = clampByte((int) (245 * hubFactor));
                    g = clampByte((int) (190 * hubFactor));
                    b = clampByte((int) (32 * hubFactor));
                }

                img.setColor(x, y, abgr(1.0F, r, g, b));
            }
        }

        return img;
    }

    /**
     * Dibuja una pistola estilizada apuntando hacia arriba (-Y, 0 deg) con contorno
     * oscuro, corredera/canon con brillo metalico, mira, guardamonte, gatillo y cacha.
     */
    private static NativeImage createGunNativeImage(int size) {
        NativeImage img = new NativeImage(size, size, true);
        float cx = size / 2.0F;
        float cy = size / 2.0F;
        float s = size / 160.0F;

        // 1. Contorno oscuro alrededor de toda la silueta de la pistola
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float px = (x + 0.5F - cx) / s;
                float py = (y + 0.5F - cy) / s;

                if (isGunSilhouette(px, py, 2.2F)) {
                    img.setColor(x, y, abgr(0.95F, 0x0E, 0x0F, 0x14));
                } else {
                    img.setColor(x, y, 0x00000000);
                }
            }
        }

        // 2. Detalles interiores de la pistola
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float px = (x + 0.5F - cx) / s;
                float py = (y + 0.5F - cy) / s;

                // Canon estrecho en la punta superior (-54 a -32 en Y)
                boolean inNarrowBarrel = (Math.abs(px) <= 4.2F) && (py >= -54.0F && py <= -30.0F);
                // Boca / canula dorada en la punta
                boolean inMuzzle = (Math.abs(px) <= 5.2F) && (py >= -56.0F && py <= -51.0F);
                // Corredera principal (-32 a +8 en Y)
                boolean inSlide = (Math.abs(px) <= 7.2F) && (py > -30.0F && py <= 8.0F);
                // Brillo metalico en el lado izquierdo de la corredera
                boolean inSlideHighlight = (px >= -5.2F && px <= -2.2F) && (py >= -50.0F && py <= 6.0F);
                // Ventana de expulsion a la derecha de la corredera
                boolean inEjectionPort = (px >= 1.5F && px <= 5.5F) && (py >= -18.0F && py <= -7.0F);
                // Mira frontal y trasera
                boolean inFrontSight = (Math.abs(px) <= 2.0F) && (py >= -59.0F && py <= -54.0F);
                boolean inRearSight = (Math.abs(px) <= 6.5F) && (py >= 5.0F && py <= 9.0F);

                // Empunadura / cacha inclinada hacia abajo y ligeramente a la derecha
                float gripCenterX = 2.0F + Math.max(0.0F, py - 4.0F) * 0.26F;
                float gripHalfWidth = 6.2F + Math.max(0.0F, py - 4.0F) * 0.04F;
                boolean inGrip = (py >= 4.0F && py <= 34.0F) && (Math.abs(px - gripCenterX) <= gripHalfWidth);
                // Ranuras decorativas en la cacha
                boolean inGripGroove = inGrip && (py >= 11.0F && py <= 30.0F)
                        && (Math.abs(px - gripCenterX) <= gripHalfWidth - 2.2F)
                        && (((int) Math.floor(py)) % 4 == 0);

                // Guardamonte y gatillo justo detras del canon (+6 a +17 en Y, hacia -X)
                boolean inTriggerGuardOuter = (px >= -11.0F && px <= 1.0F) && (py >= 6.0F && py <= 17.0F);
                boolean inTriggerGuardHole = (px >= -8.8F && px <= -0.8F) && (py >= 8.2F && py <= 14.8F);
                boolean inTrigger = (px >= -5.2F && px <= -2.2F) && (py >= 8.2F && py <= 13.0F);

                // Perno / pasador central en el pivote (0, 0)
                float distPivot = (float) Math.hypot(px, py);
                boolean inPivotRing = distPivot <= 4.6F;
                boolean inPivotCore = distPivot <= 2.6F;

                if (inPivotCore) {
                    img.setColor(x, y, abgr(1.0F, 0xFF, 0xE2, 0x6A));
                } else if (inPivotRing) {
                    img.setColor(x, y, abgr(1.0F, 0xF5, 0xB8, 0x1C));
                } else if (inFrontSight || inRearSight) {
                    img.setColor(x, y, abgr(1.0F, 0x9AA4B8, 0xA6B0C4, 0xB8C2D6));
                } else if (inMuzzle) {
                    img.setColor(x, y, abgr(1.0F, 0xFF, 0xCC, 0x2E));
                } else if (inEjectionPort) {
                    img.setColor(x, y, abgr(1.0F, 0x1D, 0x20, 0x28));
                } else if (inSlideHighlight) {
                    img.setColor(x, y, abgr(1.0F, 0x8A, 0x95, 0xAA));
                } else if (inNarrowBarrel || inSlide) {
                    img.setColor(x, y, abgr(1.0F, 0x46, 0x4E, 0x60));
                } else if (inTrigger) {
                    img.setColor(x, y, abgr(1.0F, 0xC8, 0x4B, 0x31));
                } else if (inTriggerGuardOuter && !inTriggerGuardHole) {
                    img.setColor(x, y, abgr(1.0F, 0x3B, 0x41, 0x50));
                } else if (inGripGroove) {
                    img.setColor(x, y, abgr(1.0F, 0x4A, 0x24, 0x10));
                } else if (inGrip) {
                    img.setColor(x, y, abgr(1.0F, 0x8C, 0x49, 0x24));
                }
            }
        }

        return img;
    }

    private static boolean isGunSilhouette(float px, float py, float pad) {
        boolean barrel = (Math.abs(px) <= 4.2F + pad) && (py >= -54.0F - pad && py <= -30.0F + pad);
        boolean muzzle = (Math.abs(px) <= 5.2F + pad) && (py >= -56.0F - pad && py <= -51.0F + pad);
        boolean slide = (Math.abs(px) <= 7.2F + pad) && (py > -30.0F - pad && py <= 8.0F + pad);
        boolean frontSight = (Math.abs(px) <= 2.0F + pad) && (py >= -59.0F - pad && py <= -54.0F + pad);
        boolean rearSight = (Math.abs(px) <= 6.5F + pad) && (py >= 5.0F - pad && py <= 9.0F + pad);

        float gripCenterX = 2.0F + Math.max(0.0F, py - 4.0F) * 0.26F;
        float gripHalfWidth = 6.2F + Math.max(0.0F, py - 4.0F) * 0.04F;
        boolean grip = (py >= 4.0F - pad && py <= 34.0F + pad)
                && (Math.abs(px - gripCenterX) <= gripHalfWidth + pad);

        boolean guard = (px >= -11.0F - pad && px <= 1.0F + pad) && (py >= 6.0F - pad && py <= 17.0F + pad);
        boolean pivot = Math.hypot(px, py) <= 4.6F + pad;

        return barrel || muzzle || slide || frontSight || rearSight || grip || guard || pivot;
    }

    private static int clampByte(int value) {
        return Math.max(0, Math.min(255, value));
    }

    // NativeImage en Minecraft usa formato ABGR
    private static int abgr(float alpha, int r, int g, int b) {
        int a = clampByte((int) (alpha * 255.0F));
        return ((a & 0xFF) << 24)
                | ((clampByte(b) & 0xFF) << 16)
                | ((clampByte(g) & 0xFF) << 8)
                | (clampByte(r) & 0xFF);
    }
}
