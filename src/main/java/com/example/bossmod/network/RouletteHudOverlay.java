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
            0xFF141418, // Negro
            0xFF38D6FF, // Celeste
            0xFFFF7A1A, // Naranja
            0xFF28D848, // Verde
            0xFF2448FF, // Azul
            0xFFFFE024, // Amarillo
            0xFF8B2BFF, // Morado
            0xFFFF45C8  // Rosa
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
        if (radius < 54) {
            radius = 54;
        }

        // Aro exterior dorado tipo feria
        int rimOuter = radius + 8;
        context.fill(cx - rimOuter, cy - rimOuter, cx + rimOuter, cy + rimOuter, 0xFFE6A817);
        context.fill(cx - radius - 2, cy - radius - 2, cx + radius + 2, cy + radius + 2, 0xFF1C1C24);

        // Dibujar 8 sectores circulares mediante bandas radiales rellenas
        int stepsPerSlice = 14;
        int totalSteps = ModRouletteNetworking.SEGMENT_COUNT * stepsPerSlice;
        float angleOffsetRad = (float) Math.toRadians(RouletteClientState.getCurrentAngleDeg() - 90.0F);

        for (int s = 0; s < ModRouletteNetworking.SEGMENT_COUNT; s++) {
            int color = SEGMENT_COLORS[s];
            for (int k = 0; k < stepsPerSlice; k++) {
                int stepIdx = s * stepsPerSlice + k;
                float a0 = angleOffsetRad + (float) (2.0 * Math.PI * stepIdx / totalSteps);
                float a1 = angleOffsetRad + (float) (2.0 * Math.PI * (stepIdx + 1) / totalSteps);
                float midA = 0.5F * (a0 + a1);

                for (int r = 8; r < radius; r += 2) {
                    int px = Math.round(cx + (float) Math.cos(midA) * r);
                    int py = Math.round(cy + (float) Math.sin(midA) * r);
                    context.fill(px - 1, py - 1, px + 2, py + 2, color);
                }
            }
        }

        // Luces alrededor del aro dorado
        int bulbCount = 16;
        for (int i = 0; i < bulbCount; i++) {
            double ang = (2.0 * Math.PI * i) / bulbCount;
            int bx = cx + (int) Math.round(Math.cos(ang) * (radius + 4));
            int by = cy + (int) Math.round(Math.sin(ang) * (radius + 4));
            context.fill(bx - 2, by - 2, bx + 2, by + 2, 0xFFFFF3A1);
        }

        // Pistola giratoria en el centro apuntando hacia el borde
        renderSpinningGun(context, cx, cy, radius, RouletteClientState.getCurrentAngleDeg());

        // Etiqueta del resultado cuando frena
        if (!RouletteClientState.isSpinning() && RouletteClientState.getResultIndex() >= 0) {
            String label = "Color: " + ModRouletteNetworking.getColorName(RouletteClientState.getResultIndex());
            int lw = textRenderer.getWidth(label);
            context.fill(cx - lw / 2 - 8, cy + radius + 14, cx + lw / 2 + 8, cy + radius + 30, 0xDD101016);
            context.drawCenteredTextWithShadow(textRenderer, label, cx, cy + radius + 18, 0xFFFFE04A);
        }
    }

    private static void renderSpinningGun(DrawContext context, int cx, int cy, int wheelRadius, float angleDeg) {
        double rad = Math.toRadians(angleDeg - 90.0);
        double cos = Math.cos(rad);
        double sin = Math.sin(rad);

        int gunLength = Math.max(24, wheelRadius / 2);
        int barrelThickness = 4;

        // Canon/cuerpo alargado rotado desde el centro hacia afuera
        for (int d = -6; d <= gunLength; d++) {
            int gx = cx + (int) Math.round(cos * d);
            int gy = cy + (int) Math.round(sin * d);
            int bodyColor = d > gunLength - 8 ? 0xFFFFD43B : 0xFF3A3F4B;
            context.fill(gx - barrelThickness / 2, gy - barrelThickness / 2,
                    gx + barrelThickness / 2 + 1, gy + barrelThickness / 2 + 1, bodyColor);
        }

        // Empunadura perpendicular cerca del centro
        double perpRad = rad + Math.PI / 2.0;
        double pCos = Math.cos(perpRad);
        double pSin = Math.sin(perpRad);
        for (int h = 0; h <= 10; h++) {
            int hx = cx + (int) Math.round(pCos * h);
            int hy = cy + (int) Math.round(pSin * h);
            context.fill(hx - 2, hy - 2, hx + 3, hy + 3, 0xFF6E3B1E);
        }

        // Pivote central dorado
        context.fill(cx - 5, cy - 5, cx + 6, cy + 6, 0xFFF5B81C);
    }
}
