package com.example.bossmod.client.roulette;

import com.example.bossmod.BossMod;
import com.example.bossmod.network.ModRouletteNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.Identifier;

public final class RouletteHudOverlay {

    public static final Identifier GUN_TEXTURE =
            Identifier.of(BossMod.MOD_ID, "textures/gui/roulette_gun.png");

    // Orden exacto de 8 colores: Negro, Celeste, Naranja, Verde, Azul, Amarillo, Morado, Rosa
    private static final int[] SEGMENT_COLORS = {
            0xFF16161C, // Negro
            0xFF28D8FF, // Celeste
            0xFFFF5A1F, // Naranja
            0xFF26E038, // Verde
            0xFF2244FF, // Azul
            0xFFFFE41E, // Amarillo
            0xFF8A2BE2, // Morado
            0xFFFF38C4  // Rosa
    };

    private static final int[] SEGMENT_HIGHLIGHTS = {
            0xFF4A4A58, // Brillo Negro
            0xFF9CF0FF, // Brillo Celeste
            0xFFFFB478, // Brillo Naranja
            0xFF9CFF9E, // Brillo Verde
            0xFF8CA6FF, // Brillo Azul
            0xFFFFF799, // Brillo Amarillo
            0xFFD09CFF, // Brillo Morado
            0xFFFFA8E6  // Brillo Rosa
    };

    private RouletteHudOverlay() {
    }

    public static void render(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null) {
            return;
        }

        float deltaSec = tickCounter.getTickDelta(false) / 20.0F;
        RouletteClientState.update(deltaSec);

        TextRenderer textRenderer = client.textRenderer;
        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();

        renderAnnouncement(context, textRenderer);

        if (RouletteClientState.isVisible()) {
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
        int cx = screenWidth / 2;
        int cy = screenHeight / 2;
        int radius = Math.min(screenWidth, screenHeight) / 4;
        if (radius < 62) {
            radius = 62;
        }

        int rimThickness = Math.max(9, radius / 8);
        int outerRadius = radius + rimThickness;
        double timeSec = System.nanoTime() / 1_000_000_000.0;

        // 1. Halo exterior sutil y aro dorado circular
        fillCircle(context, cx, cy, outerRadius + 2, 0x88F5B81C);
        fillCircle(context, cx, cy, outerRadius, 0xFFD9940B);
        fillRing(context, cx, cy, outerRadius - 2, outerRadius - rimThickness + 3, 0xFFFFCC33);
        fillCircle(context, cx, cy, radius + 2, 0xFF191920);

        // 2. 8 gajos circulares en rotacion
        float wheelAngleDeg = RouletteClientState.getCurrentAngleDeg();
        float baseAngleRad = (float) Math.toRadians(wheelAngleDeg - 90.0F);
        int stepsPerSlice = 20;
        int totalSteps = ModRouletteNetworking.SEGMENT_COUNT * stepsPerSlice;

        for (int s = 0; s < ModRouletteNetworking.SEGMENT_COUNT; s++) {
            int baseColor = SEGMENT_COLORS[s];
            int highlightColor = SEGMENT_HIGHLIGHTS[s];

            for (int k = 0; k < stepsPerSlice; k++) {
                int stepIdx = s * stepsPerSlice + k;
                float a0 = baseAngleRad + (float) (2.0 * Math.PI * stepIdx / totalSteps);
                float a1 = baseAngleRad + (float) (2.0 * Math.PI * (stepIdx + 1) / totalSteps);
                float midA = 0.5F * (a0 + a1);

                // Linea divisoria oscura entre segmentos
                boolean isBorder = (k == 0);

                for (int r = 10; r < radius; r += 2) {
                    int px = Math.round(cx + (float) Math.cos(midA) * r);
                    int py = Math.round(cy + (float) Math.sin(midA) * r);

                    int pixelColor;
                    if (isBorder) {
                        pixelColor = 0xFF141418;
                    } else if (r > radius - 10) {
                        pixelColor = highlightColor;
                    } else {
                        pixelColor = baseColor;
                    }

                    context.fill(px - 1, py - 1, px + 2, py + 2, pixelColor);
                }
            }

            // Destellos (bokeh / sparkles) dentro de cada gajo como en la imagen
            float sliceCenterRad = baseAngleRad + (float) ((s + 0.5) * (2.0 * Math.PI / ModRouletteNetworking.SEGMENT_COUNT));
            renderSliceSparkles(context, cx, cy, radius, sliceCenterRad, s, highlightColor, timeSec);
        }

        // 3. Luces / bombillas alrededor del aro dorado
        int bulbCount = 16;
        int bulbOrbitRadius = radius + rimThickness / 2 + 1;
        for (int i = 0; i < bulbCount; i++) {
            double ang = (2.0 * Math.PI * i) / bulbCount + Math.toRadians(wheelAngleDeg * 0.25);
            int bx = cx + (int) Math.round(Math.cos(ang) * bulbOrbitRadius);
            int by = cy + (int) Math.round(Math.sin(ang) * bulbOrbitRadius);

            boolean lit = ((i + (int) (timeSec * 6.0)) % 2) == 0;
            fillCircle(context, bx, by, 3, lit ? 0xFFFFF8B8 : 0xFFC78608);
            fillCircle(context, bx, by, 1, 0xFFFFFFFF);
        }

        // 4. Pistola giratoria en el centro (reemplaza el marcador superior)
        renderSpinningGun(context, cx, cy, radius, wheelAngleDeg);

        // 5. Etiqueta inferior cuando termina de girar
        if (!RouletteClientState.isSpinning() && RouletteClientState.getResultIndex() >= 0) {
            String label = "Color: " + ModRouletteNetworking.getColorName(RouletteClientState.getResultIndex());
            int lw = textRenderer.getWidth(label);
            context.fill(cx - lw / 2 - 8, cy + outerRadius + 10, cx + lw / 2 + 8, cy + outerRadius + 26, 0xDD101016);
            context.drawCenteredTextWithShadow(textRenderer, label, cx, cy + outerRadius + 14, 0xFFFFE04A);
        }
    }

    private static void renderSliceSparkles(
            DrawContext context,
            int cx,
            int cy,
            int radius,
            float sliceCenterRad,
            int segmentIndex,
            int highlightColor,
            double timeSec
    ) {
        double pulse = 0.75 + 0.25 * Math.sin(timeSec * 4.0 + segmentIndex);

        // Destello principal mas grande y suave
        float r1 = radius * 0.62F;
        float spread1 = 0.06F * (float) Math.sin(timeSec * 1.5 + segmentIndex * 2.0);
        int x1 = Math.round(cx + (float) Math.cos(sliceCenterRad + spread1) * r1);
        int y1 = Math.round(cy + (float) Math.sin(sliceCenterRad + spread1) * r1);
        fillCircle(context, x1, y1, (int) Math.round(5 * pulse), (highlightColor & 0x00FFFFFF) | 0x66000000);
        fillCircle(context, x1, y1, 2, 0xCCFFFFFF);

        // Dos chispas pequenas tipo burbuja/estrella
        float r2 = radius * 0.40F;
        int x2 = Math.round(cx + (float) Math.cos(sliceCenterRad - 0.11F) * r2);
        int y2 = Math.round(cy + (float) Math.sin(sliceCenterRad - 0.11F) * r2);
        fillCircle(context, x2, y2, 2, 0xAAFFFFFF);

        float r3 = radius * 0.78F;
        int x3 = Math.round(cx + (float) Math.cos(sliceCenterRad + 0.09F) * r3);
        int y3 = Math.round(cy + (float) Math.sin(sliceCenterRad + 0.09F) * r3);
        fillCircle(context, x3, y3, 1, 0xEEFFFFFF);
    }

    private static void renderSpinningGun(DrawContext context, int cx, int cy, int wheelRadius, float angleDeg) {
        double rad = Math.toRadians(angleDeg - 90.0);
        double cos = Math.cos(rad);
        double sin = Math.sin(rad);

        int gunLength = Math.max(28, (int) (wheelRadius * 0.56F));

        // Borde oscuro del canon para darle contraste sobre cualquier color
        for (int d = -8; d <= gunLength + 1; d++) {
            int gx = cx + (int) Math.round(cos * d);
            int gy = cy + (int) Math.round(sin * d);
            fillCircle(context, gx, gy, 4, 0xFF141418);
        }

        // Cuerpo y canon metalico de la pistola apuntando hacia el segmento
        for (int d = -7; d <= gunLength; d++) {
            int gx = cx + (int) Math.round(cos * d);
            int gy = cy + (int) Math.round(sin * d);
            int color = (d >= gunLength - 6) ? 0xFFFFD43B : (d > 4 ? 0xFF5A6272 : 0xFF3A3F4B);
            fillCircle(context, gx, gy, 2, color);
        }

        // Empunadura / cacha en angulo recto
        double perpRad = rad + Math.PI / 2.0;
        double pCos = Math.cos(perpRad);
        double pSin = Math.sin(perpRad);
        for (int h = 0; h <= 11; h++) {
            int hx = cx + (int) Math.round(pCos * h);
            int hy = cy + (int) Math.round(pSin * h);
            fillCircle(context, hx, hy, 3, 0xFF141418);
            fillCircle(context, hx, hy, 2, 0xFF8C4A27);
        }

        // Medallon central dorado giratorio
        fillCircle(context, cx, cy, 8, 0xFF141418);
        fillCircle(context, cx, cy, 6, 0xFFF5B81C);
        fillCircle(context, cx - 1, cy - 1, 3, 0xFFFFF099);
    }

    private static void fillCircle(DrawContext context, int cx, int cy, int r, int color) {
        if (r <= 0) {
            context.fill(cx, cy, cx + 1, cy + 1, color);
            return;
        }
        int r2 = r * r;
        for (int dy = -r; dy <= r; dy++) {
            int dy2 = dy * dy;
            for (int dx = -r; dx <= r; dx++) {
                if (dx * dx + dy2 <= r2) {
                    context.fill(cx + dx, cy + dy, cx + dx + 1, cy + dy + 1, color);
                }
            }
        }
    }

    private static void fillRing(DrawContext context, int cx, int cy, int outerR, int innerR, int color) {
        int out2 = outerR * outerR;
        int in2 = Math.max(0, innerR) * Math.max(0, innerR);
        for (int dy = -outerR; dy <= outerR; dy++) {
            int dy2 = dy * dy;
            for (int dx = -outerR; dx <= outerR; dx++) {
                int d2 = dx * dx + dy2;
                if (d2 <= out2 && d2 >= in2) {
                    context.fill(cx + dx, cy + dy, cx + dx + 1, cy + dy + 1, color);
                }
            }
        }
    }
}
