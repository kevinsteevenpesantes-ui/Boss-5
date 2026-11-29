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

    private static final int WHEEL_TEX_SIZE = 384;
    private static final int GUN_TEX_SIZE = 160;

    // Negro, Celeste, Naranja, Verde, Azul, Amarillo, Morado, Rosa
    private static final int[] SEGMENT_RGB = {
            0x181820,
            0x24D8FF,
            0xFF5618,
            0x22E236,
            0x2244FF,
            0xFFE41A,
            0x8A2BE2,
            0xFF34C0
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

        wheelTextureId = Identifier.of(BossMod.MOD_ID, "dynamic/roulette_wheel");
        NativeImage wheelImage = createWheelNativeImage(WHEEL_TEX_SIZE);
        client.getTextureManager().registerTexture(
                wheelTextureId,
                new NativeImageBackedTexture(wheelImage)
        );

        gunTextureId = Identifier.of(BossMod.MOD_ID, "dynamic/roulette_gun");
        NativeImage gunImage = createGunHookNativeImage(GUN_TEX_SIZE);
        client.getTextureManager().registerTexture(
                gunTextureId,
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
        if (drawSize < 136) {
            drawSize = 136;
        }
        int cx = screenWidth / 2;
        int cy = screenHeight / 2 - 4;

        float wheelAngleDeg = RouletteClientState.getCurrentAngleDeg();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        // 1. Ruleta circular que gira en circulos
        context.getMatrices().push();
        context.getMatrices().translate((float) cx, (float) cy, 0.0F);
        context.getMatrices().multiply(
                net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotationDegrees(wheelAngleDeg)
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

        // 2. Bombillas doradas en el aro exterior girando con la rueda
        int bulbOrbitR = (int) (drawSize * 0.456F);
        double timeSec = System.nanoTime() / 1_000_000_000.0;
        double wheelRad = Math.toRadians(wheelAngleDeg);
        for (int i = 0; i < 16; i++) {
            double ang = (2.0 * Math.PI * i) / 16.0 + wheelRad;
            int bx = cx + (int) Math.round(Math.cos(ang) * bulbOrbitR);
            int by = cy + (int) Math.round(Math.sin(ang) * bulbOrbitR);
            boolean lit = ((i + (int) (timeSec * 6.0)) % 2) == 0;
            int bulbColor = lit ? 0xFFFFFBE0 : 0xFFD99812;
            context.fill(bx - 2, by - 2, bx + 2, by + 2, 0xFF3A2204);
            context.fill(bx - 1, by - 1, bx + 2, by + 2, bulbColor);
        }

        // 3. Pistola fija arriba como gancho indicador (no gira, se queda quieta)
        int gunDrawSize = Math.max(54, (int) (drawSize * 0.34F));
        int gunCenterX = cx;
        int gunCenterY = cy - drawSize / 2 + 2;
        context.drawTexture(
                RenderLayer::getGuiTextured,
                gunTextureId,
                gunCenterX - gunDrawSize / 2,
                gunCenterY - gunDrawSize / 2,
                0.0F,
                0.0F,
                gunDrawSize,
                gunDrawSize,
                gunDrawSize,
                gunDrawSize
        );

        // 4. Resultado por encima de la barra de hambre/vida
        if (!RouletteClientState.isSpinning() && RouletteClientState.getResultIndex() >= 0) {
            String label = "Color: " + ModRouletteNetworking.getColorName(RouletteClientState.getResultIndex());
            int lw = textRenderer.getWidth(label);
            int ly = Math.min(cy + drawSize / 2 + 8, screenHeight - 62);
            context.fill(cx - lw / 2 - 8, ly - 2, cx + lw / 2 + 8, ly + 12, 0xDD101016);
            context.drawCenteredTextWithShadow(textRenderer, label, cx, ly, 0xFFFFE04A);
        }
    }

    private static NativeImage createWheelNativeImage(int size) {
        NativeImage img = new NativeImage(size, size, true);
        float center = size / 2.0F;
        float outerRimRadius = size * 0.486F;
        float innerRimRadius = size * 0.422F;
        float wheelRadius = size * 0.415F;
        float hubRadius = size * 0.068F;

        double[][] sparkles = {
                {0.64, -0.07, 5.5, 0.85},
                {0.44,  0.09, 3.0, 0.78},
                {0.80,  0.04, 2.2, 0.92},
                {0.56,  0.08, 4.5, 0.72}
        };

        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float dx = x + 0.5F - center;
                float dy = y + 0.5F - center;
                float dist = (float) Math.hypot(dx, dy);

                if (dist > outerRimRadius + 1.5F) {
                    img.setColorArgb(x, y, 0x00000000);
                    continue;
                }

                if (dist > outerRimRadius) {
                    float alpha = Math.max(0.0F, 1.0F - (dist - outerRimRadius) / 1.5F);
                    img.setColorArgb(x, y, argb(alpha * 0.75F, 0xF5, 0xB8, 0x1C));
                    continue;
                }

                if (dist >= innerRimRadius) {
                    float t = (dist - innerRimRadius) / Math.max(0.001F, outerRimRadius - innerRimRadius);
                    float shine = 0.74F + 0.26F * (float) Math.sin(t * Math.PI);
                    int r = clampByte((int) (255 * shine));
                    int g = clampByte((int) (206 * shine));
                    int b = clampByte((int) (42 * shine));
                    img.setColorArgb(x, y, argb(1.0F, r, g, b));
                    continue;
                }

                if (dist > wheelRadius) {
                    img.setColorArgb(x, y, argb(1.0F, 0x14, 0x14, 0x1A));
                    continue;
                }

                double degFromTop = (Math.toDegrees(Math.atan2(dy, dx)) + 90.0 + 360.0) % 360.0;
                double sliceSpan = 360.0 / ModRouletteNetworking.SEGMENT_COUNT;
                int segIdx = (int) (degFromTop / sliceSpan) % ModRouletteNetworking.SEGMENT_COUNT;
                double localDeg = degFromTop - segIdx * sliceSpan;

                if (localDeg < 1.1 || localDeg > sliceSpan - 1.1) {
                    img.setColorArgb(x, y, argb(1.0F, 0x16, 0x16, 0x1E));
                    continue;
                }

                int rgb = SEGMENT_RGB[segIdx];
                int baseR = (rgb >> 16) & 0xFF;
                int baseG = (rgb >> 8) & 0xFF;
                int baseB = rgb & 0xFF;

                float normR = dist / wheelRadius;
                float edgeGlow = (float) Math.pow(Math.max(0.0F, (normR - 0.52F) / 0.48F), 1.5);
                float centerShade = 0.86F + 0.14F * normR;

                int r = clampByte((int) (baseR * centerShade + 70 * edgeGlow));
                int g = clampByte((int) (baseG * centerShade + 70 * edgeGlow));
                int b = clampByte((int) (baseB * centerShade + 70 * edgeGlow));

                double centerSliceDeg = segIdx * sliceSpan + sliceSpan * 0.5;
                double diffRad = Math.toRadians(localDeg - sliceSpan * 0.5);
                for (double[] sp : sparkles) {
                    float spR = (float) sp[0] * wheelRadius;
                    float spAngleOffset = (float) sp[1];
                    float spRadius = (float) sp[2] * (size / 384.0F);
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

                // Boton central dorado con borde oscuro y brillo
                if (dist <= hubRadius + 2.5F) {
                    if (dist > hubRadius) {
                        img.setColorArgb(x, y, argb(1.0F, 0x18, 0x18, 0x20));
                    } else {
                        float hubFactor = 0.78F + 0.22F * (1.0F - dist / hubRadius);
                        r = clampByte((int) (255 * hubFactor));
                        g = clampByte((int) (204 * hubFactor));
                        b = clampByte((int) (36 * hubFactor));
                    }
                }

                img.setColorArgb(x, y, argb(1.0F, r, g, b));
            }
        }

        return img;
    }

    /**
     * Dibuja una pistola fija arriba como gancho indicador apuntando hacia abajo (+Y),
     * con contorno oscuro grueso estilo comic/HUD, corredera, canon, guardamonte y cacha.
     */
    private static NativeImage createGunHookNativeImage(int size) {
        NativeImage img = new NativeImage(size, size, true);
        float cx = size / 2.0F;
        float cy = size / 2.0F;
        float s = size / 160.0F;

        // 1. Contorno oscuro grueso alrededor del gancho-pistola
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float px = (x + 0.5F - cx) / s;
                float py = (y + 0.5F - cy) / s;

                if (isGunHookSilhouette(px, py, 3.6F)) {
                    img.setColorArgb(x, y, argb(1.0F, 0x10, 0x10, 0x14));
                } else {
                    img.setColorArgb(x, y, 0x00000000);
                }
            }
        }

        // 2. Detalles interiores de la pistola apuntando hacia abajo (+Y)
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float px = (x + 0.5F - cx) / s;
                float py = (y + 0.5F - cy) / s;

                // Cuerpo / corredera superior (-36 a +4)
                boolean inSlide = (Math.abs(px) <= 8.5F) && (py >= -36.0F && py <= 4.0F);
                boolean inSlideHighlight = (px >= -6.2F && px <= -2.5F) && (py >= -34.0F && py <= 2.0F);

                // Canon / punta inferior apuntando hacia abajo hacia la ruleta (+4 a +44)
                boolean inBarrel = (Math.abs(px) <= 4.6F) && (py > 4.0F && py <= 40.0F);
                boolean inMuzzleTip = (Math.abs(px) <= 5.6F) && (py > 40.0F && py <= 45.0F);

                // Empunadura / cacha hacia arriba y ligeramente a la derecha (-34 a -6)
                float gripCenterX = 2.5F + Math.max(0.0F, -6.0F - py) * 0.22F;
                boolean inGrip = (py >= -34.0F && py <= -6.0F) && (Math.abs(px - gripCenterX) <= 6.2F);

                // Guardamonte y gatillo en el lado izquierdo (+2 a +14 en Y)
                boolean inGuardOuter = (px >= -12.5F && px <= -1.0F) && (py >= 2.0F && py <= 14.0F);
                boolean inGuardHole = (px >= -10.0F && px <= -2.5F) && (py >= 4.2F && py <= 11.8F);
                boolean inTrigger = (px >= -6.5F && px <= -3.5F) && (py >= 4.5F && py <= 9.5F);

                if (inMuzzleTip) {
                    img.setColorArgb(x, y, argb(1.0F, 0xFF, 0xD2, 0x38));
                } else if (inBarrel) {
                    img.setColorArgb(x, y, argb(1.0F, 0x52, 0x5A, 0x6E));
                } else if (inSlideHighlight) {
                    img.setColorArgb(x, y, argb(1.0F, 0x95, 0xA0, 0xB5));
                } else if (inSlide) {
                    img.setColorArgb(x, y, argb(1.0F, 0x45, 0x4D, 0x5E));
                } else if (inTrigger) {
                    img.setColorArgb(x, y, argb(1.0F, 0xE0, 0x48, 0x2E));
                } else if (inGuardOuter && !inGuardHole) {
                    img.setColorArgb(x, y, argb(1.0F, 0x3D, 0x43, 0x52));
                } else if (inGrip) {
                    img.setColorArgb(x, y, argb(1.0F, 0x94, 0x4E, 0x26));
                }
            }
        }

        return img;
    }

    private static boolean isGunHookSilhouette(float px, float py, float pad) {
        boolean slide = (Math.abs(px) <= 8.5F + pad) && (py >= -36.0F - pad && py <= 4.0F + pad);
        boolean barrel = (Math.abs(px) <= 4.6F + pad) && (py > 4.0F - pad && py <= 40.0F + pad);
        boolean muzzle = (Math.abs(px) <= 5.6F + pad) && (py > 40.0F - pad && py <= 45.0F + pad);
        float gripCenterX = 2.5F + Math.max(0.0F, -6.0F - py) * 0.22F;
        boolean grip = (py >= -34.0F - pad && py <= -6.0F + pad) && (Math.abs(px - gripCenterX) <= 6.2F + pad);
        boolean guard = (px >= -12.5F - pad && px <= -1.0F + pad) && (py >= 2.0F - pad && py <= 14.0F + pad);
        return slide || barrel || muzzle || grip || guard;
    }

    private static int clampByte(int value) {
        return Math.max(0, Math.min(255, value));
    }

    private static int argb(float alpha, int r, int g, int b) {
        int a = clampByte((int) (alpha * 255.0F));
        return ((a & 0xFF) << 24)
                | ((clampByte(r) & 0xFF) << 16)
                | ((clampByte(g) & 0xFF) << 8)
                | (clampByte(b) & 0xFF);
    }
}
