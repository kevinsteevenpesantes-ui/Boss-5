package com.example.bossmod.client.roulette;

import com.example.bossmod.BossMod;
import com.example.bossmod.network.ModRouletteNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

import java.io.InputStream;
import java.util.Optional;

public final class RouletteHudOverlay {

    private static final int WHEEL_TEX_SIZE = 512;
    private static final int GUN_TEX_SIZE = 160;

    public static final Identifier CUSTOM_GUN_TEXTURE =
            Identifier.of(BossMod.MOD_ID, "textures/gui/roulette_gun.png");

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
        NativeImage gunImage = loadCustomGunOrGenerate(client, GUN_TEX_SIZE);
        client.getTextureManager().registerTexture(
                gunTextureId,
                new NativeImageBackedTexture(gunImage)
        );

        texturesInitialized = true;
    }

    private static NativeImage loadCustomGunOrGenerate(MinecraftClient client, int fallbackSize) {
        try {
            if (client.getResourceManager() != null) {
                Optional<Resource> res = client.getResourceManager().getResource(CUSTOM_GUN_TEXTURE);
                if (res.isPresent()) {
                    try (InputStream stream = res.get().getInputStream()) {
                        return NativeImage.read(stream);
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return createGunHookNativeImage(fallbackSize);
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
        double timeSec = System.nanoTime() / 1_000_000_000.0;

        // 1. Animacion de noche con grieta negra y gris
        if (RouletteClientState.isNightRiftActive()) {
            renderBlackGrayRiftAnimation(context, screenWidth, screenHeight, RouletteClientState.getNightRiftProgress(), timeSec);
        }

        // 2. Aviso global (esquina superior izquierda, ocultable con O)
        renderAnnouncement(context, textRenderer);

        // 3. Ruleta con animaciones luminosas + pistola fija arriba como gancho
        if (RouletteClientState.isVisible() && wheelTextureId != null && gunTextureId != null) {
            renderWheel(context, textRenderer, screenWidth, screenHeight, timeSec);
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

    private static void renderWheel(
            DrawContext context,
            TextRenderer textRenderer,
            int screenWidth,
            int screenHeight,
            double timeSec
    ) {
        int drawSize = Math.min(screenWidth, screenHeight) / 2;
        if (drawSize < 144) {
            drawSize = 144;
        }
        int cx = screenWidth / 2;
        int cy = screenHeight / 2;
        int radius = drawSize / 2;

        float wheelAngleDeg = RouletteClientState.getCurrentAngleDeg();

        // Pulso sutil de escala cuando gira o brilla
        float pulseScale = 1.0F + 0.015F * (float) Math.sin(timeSec * 8.0);

        // 1. Ruleta circular giratoria
        context.getMatrices().push();
        context.getMatrices().translate((float) cx, (float) cy, 0.0F);
        context.getMatrices().multiply(RotationAxis.POSITIVE_Z.rotationDegrees(wheelAngleDeg));
        context.getMatrices().scale(pulseScale, pulseScale, 1.0F);
        context.drawTexture(
                RenderLayer::getGuiTextured,
                wheelTextureId,
                -radius,
                -radius,
                0.0F,
                0.0F,
                drawSize,
                drawSize,
                drawSize,
                drawSize
        );

        // 2. Animaciones luminosas en los 8 colores (barridos de luz y destellos brillantes)
        double sliceArc = (2.0 * Math.PI) / ModRouletteNetworking.SEGMENT_COUNT;
        for (int s = 0; s < ModRouletteNetworking.SEGMENT_COUNT; s++) {
            double startAng = s * sliceArc - Math.PI / 2.0;
            double midAng = startAng + sliceArc * 0.5;

            // Ola de brillo radial que recorre cada gajo continuamente
            double wavePos = 0.25 + 0.65 * (0.5 + 0.5 * Math.sin(timeSec * 5.2 + s * 0.9));
            int waveR = (int) Math.round(radius * 0.36 * wavePos);
            int wx = (int) Math.round(Math.cos(midAng) * waveR);
            int wy = (int) Math.round(Math.sin(midAng) * waveR);
            int sweepColor = (s == 0) ? 0x55B8C0CC : 0x66FFFFFF;
            fillSoftGlow(context, wx, wy, 10, sweepColor);

            // Chispas / estrellas brillantes que orbitan y parpadean dentro del color
            for (int p = 0; p < 3; p++) {
                double phase = timeSec * (2.6 + p * 0.7) + s * 1.3 + p * 2.1;
                double angOffset = Math.sin(phase) * (sliceArc * 0.28);
                double radFactor = 0.22 + 0.14 * (0.5 + 0.5 * Math.cos(phase * 1.4));
                int px = (int) Math.round(Math.cos(midAng + angOffset) * (radius * radFactor));
                int py = (int) Math.round(Math.sin(midAng + angOffset) * (radius * radFactor));

                double twinkle = 0.5 + 0.5 * Math.sin(timeSec * 9.0 + s * 2.0 + p * 1.7);
                if (twinkle > 0.35) {
                    int sparkleSize = (p == 0 && twinkle > 0.75) ? 3 : 2;
                    int sparkColor = (s == 0) ? 0xEED0D6E0 : 0xFFFFFFFF;
                    context.fill(px - sparkleSize / 2, py - sparkleSize / 2,
                            px + sparkleSize, py + sparkleSize, sparkColor);
                }
            }
        }
        context.getMatrices().pop();

        // 3. Bombillas doradas en el aro exterior girando con la rueda
        int bulbOrbitR = (int) (drawSize * 0.456F);
        double wheelRad = Math.toRadians(wheelAngleDeg);
        for (int i = 0; i < 16; i++) {
            double ang = (2.0 * Math.PI * i) / 16.0 + wheelRad;
            int bx = cx + (int) Math.round(Math.cos(ang) * bulbOrbitR);
            int by = cy + (int) Math.round(Math.sin(ang) * bulbOrbitR);
            boolean lit = ((i + (int) (timeSec * 7.0)) % 2) == 0;
            int bulbColor = lit ? 0xFFFFFCE0 : 0xFFD99812;
            context.fill(bx - 2, by - 2, bx + 2, by + 2, 0xFF3A2204);
            context.fill(bx - 1, by - 1, bx + 2, by + 2, bulbColor);
        }

        // 4. Pistola fija arriba como gancho indicador (no gira, se queda quieta)
        int gunDrawSize = Math.max(58, (int) (drawSize * 0.36F));
        int gunCenterX = cx;
        int gunCenterY = cy - radius + 2;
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

        // 5. Resultado por encima de la barra de hambre/vida
        if (!RouletteClientState.isSpinning() && RouletteClientState.getResultIndex() >= 0) {
            String label = "Color: " + ModRouletteNetworking.getColorName(RouletteClientState.getResultIndex());
            int lw = textRenderer.getWidth(label);
            int ly = Math.min(cy + radius + 8, screenHeight - 62);
            context.fill(cx - lw / 2 - 8, ly - 2, cx + lw / 2 + 8, ly + 12, 0xDD101016);
            context.drawCenteredTextWithShadow(textRenderer, label, cx, ly, 0xFFFFE04A);
        }
    }

    /**
     * Animacion llamativa cuando cae NEGRO: oscurecimiento progresivo con niebla negra/gris,
     * grieta diagonal dentada con brillo gris plata y particulas oscuras/plateadas flotantes.
     */
    private static void renderBlackGrayRiftAnimation(
            DrawContext context,
            int w,
            int h,
            float progress,
            double timeSec
    ) {
        // Envolvente de apertura al inicio y cierre suave al final
        float envelope;
        if (progress < 0.18F) {
            envelope = progress / 0.18F;
        } else if (progress > 0.82F) {
            envelope = Math.max(0.0F, (1.0F - progress) / 0.18F);
        } else {
            envelope = 1.0F;
        }
        float smoothEnv = envelope * envelope * (3.0F - 2.0F * envelope);

        // 1. Velo oscuro / niebla gris-negra que cubre progresivamente el cielo
        int veilAlpha = Math.min(185, Math.round(165.0F * smoothEnv));
        context.fill(0, 0, w, h, (veilAlpha << 24) | 0x0A0B0E);

        // Bandas de niebla gris oscura ondulante
        int bandCount = 6;
        for (int b = 0; b < bandCount; b++) {
            double wave = Math.sin(timeSec * 1.8 + b * 1.25);
            int bandY = (int) ((h * (b + 0.5)) / bandCount + wave * 18.0);
            int bandH = Math.max(14, (int) (26 * smoothEnv));
            int bandAlpha = Math.min(90, Math.round(58.0F * smoothEnv));
            context.fill(0, bandY - bandH / 2, w, bandY + bandH / 2, (bandAlpha << 24) | 0x262930);
        }

        // 2. Grieta diagonal llamativa de esquina superior-izquierda a inferior-derecha (en tonos negro y gris)
        float openSpan = Math.min(1.0F, smoothEnv * 1.15F);
        int steps = 48;
        float startX = w * 0.08F;
        float startY = h * 0.12F;
        float endX = w * 0.92F;
        float endY = h * 0.88F;

        for (int i = 0; i <= steps; i++) {
            float t = (float) i / (float) steps;
            float distFromCenter = Math.abs(t - 0.5F) * 2.0F;
            if (distFromCenter > openSpan) {
                continue;
            }

            float taper = (float) Math.pow(1.0F - distFromCenter / Math.max(0.01F, openSpan), 0.65);
            float jag = (float) (Math.sin(t * 26.0 + timeSec * 7.5) * 10.0 + Math.cos(t * 47.0 - timeSec * 5.0) * 5.0) * taper;

            float gx = startX + (endX - startX) * t - jag * 0.55F;
            float gy = startY + (endY - startY) * t + jag * 0.55F;

            int rx = Math.round(gx);
            int ry = Math.round(gy);

            // Aura gris ceniza exterior
            int auraHalf = Math.max(4, Math.round(28.0F * taper * smoothEnv));
            context.fill(rx - auraHalf, ry - auraHalf, rx + auraHalf, ry + auraHalf, 0x383A4048);

            // Borde gris plata brillante de la grieta
            int rimHalf = Math.max(2, Math.round(12.0F * taper * smoothEnv));
            context.fill(rx - rimHalf, ry - rimHalf, rx + rimHalf, ry + rimHalf, 0xAABCC2CC);

            // Nucleo negro abismal en el centro de la grieta
            int coreHalf = Math.max(1, Math.round(6.5F * taper * smoothEnv));
            context.fill(rx - coreHalf, ry - coreHalf, rx + coreHalf, ry + coreHalf, 0xF2060709);
        }

        // 3. Particulas / chispas negras y grises flotando alrededor de la grieta
        int particleCount = 34;
        for (int p = 0; p < particleCount; p++) {
            double seed = p * 19.37;
            double cycle = ((timeSec * (0.35 + (p % 5) * 0.08) + seed) % 1.0);
            float tLine = (float) ((p + 0.5) / particleCount);
            float baseX = startX + (endX - startX) * tLine;
            float baseY = startY + (endY - startY) * tLine;

            double driftAng = seed + timeSec * 1.4;
            float spread = (float) (cycle * 85.0 * smoothEnv);
            int px = Math.round(baseX + (float) Math.cos(driftAng) * spread);
            int py = Math.round(baseY + (float) Math.sin(driftAng) * spread - (float) (cycle * 24.0));

            int size = (p % 3 == 0) ? 3 : 2;
            int pAlpha = Math.min(220, Math.round(190.0F * smoothEnv * (1.0F - (float) cycle * 0.6F)));
            int pColor = (p % 2 == 0) ? ((pAlpha << 24) | 0xC8CDD6) : ((pAlpha << 24) | 0x111216);
            context.fill(px - size / 2, py - size / 2, px + size, py + size, pColor);
        }
    }

    private static void fillSoftGlow(DrawContext context, int cx, int cy, int r, int argbColor) {
        int r2 = r * r;
        for (int dy = -r; dy <= r; dy++) {
            for (int dx = -r; dx <= r; dx++) {
                int d2 = dx * dx + dy * dy;
                if (d2 <= r2) {
                    float falloff = 1.0F - (float) Math.sqrt(d2) / r;
                    int baseA = (argbColor >>> 24) & 0xFF;
                    int a = Math.max(0, Math.min(255, Math.round(baseA * falloff)));
                    int c = (a << 24) | (argbColor & 0x00FFFFFF);
                    context.fill(cx + dx, cy + dy, cx + dx + 1, cy + dy + 1, c);
                }
            }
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
                {0.64, -0.07, 6.0, 0.85},
                {0.44,  0.09, 3.5, 0.78},
                {0.80,  0.04, 2.5, 0.92},
                {0.56,  0.08, 5.0, 0.72}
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
                    float spRadius = (float) sp[2] * (size / 512.0F);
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

                if (dist <= hubRadius + 3.0F) {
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

    private static NativeImage createGunHookNativeImage(int size) {
        NativeImage img = new NativeImage(size, size, true);
        float cx = size / 2.0F;
        float cy = size / 2.0F;
        float s = size / 160.0F;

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

        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float px = (x + 0.5F - cx) / s;
                float py = (y + 0.5F - cy) / s;

                boolean inSlide = (Math.abs(px) <= 8.5F) && (py >= -36.0F && py <= 4.0F);
                boolean inSlideHighlight = (px >= -6.2F && px <= -2.5F) && (py >= -34.0F && py <= 2.0F);
                boolean inBarrel = (Math.abs(px) <= 4.6F) && (py > 4.0F && py <= 40.0F);
                boolean inMuzzleTip = (Math.abs(px) <= 5.6F) && (py > 40.0F && py <= 45.0F);

                float gripCenterX = 2.5F + Math.max(0.0F, -6.0F - py) * 0.22F;
                boolean inGrip = (py >= -34.0F && py <= -6.0F) && (Math.abs(px - gripCenterX) <= 6.2F);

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
