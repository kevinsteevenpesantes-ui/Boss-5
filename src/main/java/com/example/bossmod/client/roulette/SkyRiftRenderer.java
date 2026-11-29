package com.example.bossmod.client.roulette;

import com.example.bossmod.BossMod;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.io.InputStream;
import java.util.Optional;

public final class SkyRiftRenderer {

    public static final Identifier SEAL_TEXTURE_ID =
            Identifier.of(BossMod.MOD_ID, "textures/gui/foca_minecraft.png");

    private static Identifier sealDynamicId = null;
    private static boolean sealInitialized = false;

    // Coordenadas ancladas en el cielo al activarse el evento para que no sigan la mira
    private static boolean skyAnchorSet = false;
    private static double riftWorldX = 0.0;
    private static double riftWorldY = 124.0;
    private static double riftWorldZ = -92.0;

    private SkyRiftRenderer() {
    }

    private static void ensureSealTexture(MinecraftClient client) {
        if (sealInitialized) {
            return;
        }
        if (client == null || client.getTextureManager() == null) {
            return;
        }

        NativeImage sealImage = loadCleanedSealImage(client);
        if (sealImage == null) {
            sealImage = createFallbackSealImage(128);
        }

        sealDynamicId = Identifier.of(BossMod.MOD_ID, "dynamic/sky_rift_seal");
        client.getTextureManager().registerTexture(
                sealDynamicId,
                new NativeImageBackedTexture(sealImage)
        );
        sealInitialized = true;
    }

    /**
     * Carga foca_minecraft.png y elimina el fondo blanco exterior dejando la foca limpia.
     */
    private static NativeImage loadCleanedSealImage(MinecraftClient client) {
        try {
            if (client.getResourceManager() == null) {
                return null;
            }
            Optional<Resource> res = client.getResourceManager().getResource(SEAL_TEXTURE_ID);
            if (res.isEmpty()) {
                return null;
            }
            NativeImage raw;
            try (InputStream in = res.get().getInputStream()) {
                raw = NativeImage.read(in);
            }
            if (raw == null) {
                return null;
            }

            int w = raw.getWidth();
            int h = raw.getHeight();
            NativeImage clean = new NativeImage(w, h, true);

            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int argb = raw.getColorArgb(x, y);
                    int a = (argb >>> 24) & 0xFF;
                    int r = (argb >> 16) & 0xFF;
                    int g = (argb >> 8) & 0xFF;
                    int b = argb & 0xFF;

                    if (a == 0) {
                        clean.setColorArgb(x, y, 0x00000000);
                        continue;
                    }

                    int minC = Math.min(r, Math.min(g, b));
                    int maxC = Math.max(r, Math.max(g, b));
                    if (minC >= 238 && (maxC - minC) <= 18) {
                        clean.setColorArgb(x, y, 0x00000000);
                    } else if (minC >= 216 && (maxC - minC) <= 16) {
                        float factor = (238.0F - minC) / 22.0F;
                        int outA = MathHelper.clamp((int) (a * factor), 0, 255);
                        clean.setColorArgb(x, y, (outA << 24) | (r << 16) | (g << 8) | b);
                    } else {
                        clean.setColorArgb(x, y, argb);
                    }
                }
            }

            raw.close();
            return clean;
        } catch (Exception ignored) {
            return null;
        }
    }

    /**
     * Renderiza la cobertura en espiral del cielo, la grieta anclada en la bóveda celeste
     * y la foca asomando desde el centro de la abertura.
     */
    public static void renderInSky(WorldRenderContext context) {
        if (!RouletteClientState.isNightRiftActive()) {
            skyAnchorSet = false;
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null || client.world == null) {
            return;
        }

        ensureSealTexture(client);

        float progress = MathHelper.clamp(RouletteClientState.getNightRiftProgress(), 0.0F, 1.0F);
        float skyCover = computeSkyCover(progress);
        float riftOpen = computeRiftOpen(progress);

        if (skyCover <= 0.005F && riftOpen <= 0.005F) {
            return;
        }

        MatrixStack matrices = context.matrixStack();
        if (matrices == null) {
            return;
        }

        Vec3d cameraPos = context.camera().getPos();

        // Fija la posición de la grieta en el cielo al comenzar el evento
        if (!skyAnchorSet) {
            riftWorldX = cameraPos.x;
            riftWorldY = Math.max(118.0, cameraPos.y + 56.0);
            riftWorldZ = cameraPos.z - 92.0;
            skyAnchorSet = true;
        }

        double timeSec = System.nanoTime() / 1_000_000_000.0;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        Tessellator tessellator = Tessellator.getInstance();

        // 1. Manto / remolino en espiral que cubre progresivamente el cielo en negro y gris
        if (skyCover > 0.005F) {
            renderSkySwirlDome(tessellator, matrices, cameraPos, skyCover, timeSec);
        }

        // 2. Grieta anclada en el cielo + vórtice concentrado + foca asomando en el centro
        if (riftOpen > 0.005F) {
            renderAnchoredSkyRift(tessellator, matrices, cameraPos, riftOpen, timeSec);
        }

        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private static float computeSkyCover(float progress) {
        if (progress < 0.12F) {
            float t = progress / 0.12F;
            return 1.0F - (float) Math.pow(1.0F - t, 2.4);
        } else if (progress > 0.88F) {
            float t = Math.max(0.0F, (1.0F - progress) / 0.12F);
            return t * t * (3.0F - 2.0F * t);
        }
        return 1.0F;
    }

    private static float computeRiftOpen(float progress) {
        if (progress < 0.04F) {
            return 0.0F;
        } else if (progress < 0.18F) {
            float t = (progress - 0.04F) / 0.14F;
            return t * t * (3.0F - 2.0F * t);
        } else if (progress > 0.87F) {
            float t = Math.max(0.0F, (1.0F - progress) / 0.13F);
            return t * t * (3.0F - 2.0F * t);
        }
        return 1.0F;
    }

    /**
     * Dibuja un domo celeste en espiral que va cubriendo el cielo con bandas negras y grises.
     */
    private static void renderSkySwirlDome(
            Tessellator tessellator,
            MatrixStack matrices,
            Vec3d cameraPos,
            float skyCover,
            double timeSec
    ) {
        matrices.push();
        matrices.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);

        Matrix4f mat = matrices.peek().getPositionMatrix();
        float radius = 155.0F;
        int rings = 20;
        int sectors = 60;
        float maxPolar = MathHelper.lerp(skyCover, (float) (Math.PI * 0.20), (float) (Math.PI * 0.75));

        for (int i = 0; i < rings; i++) {
            float v0 = i / (float) rings;
            float v1 = (i + 1) / (float) rings;

            float phi0 = v0 * maxPolar;
            float phi1 = v1 * maxPolar;

            float sinPhi0 = (float) Math.sin(phi0);
            float cosPhi0 = (float) Math.cos(phi0);
            float sinPhi1 = (float) Math.sin(phi1);
            float cosPhi1 = (float) Math.cos(phi1);

            BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);

            for (int j = 0; j <= sectors; j++) {
                float u = j / (float) sectors;
                float baseTheta = (float) (u * Math.PI * 2.0);
                float twist = (float) (timeSec * 0.9 - v0 * 5.6 + Math.sin(baseTheta * 3.0 - timeSec * 1.4) * 0.14);
                float theta = baseTheta + twist;

                float x0 = (float) (cameraPos.x + radius * sinPhi0 * Math.cos(theta));
                float y0 = (float) (cameraPos.y + radius * cosPhi0);
                float z0 = (float) (cameraPos.z + radius * sinPhi0 * Math.sin(theta));

                float x1 = (float) (cameraPos.x + radius * sinPhi1 * Math.cos(theta));
                float y1 = (float) (cameraPos.y + radius * cosPhi1);
                float z1 = (float) (cameraPos.z + radius * sinPhi1 * Math.sin(theta));

                double vortexWave = Math.sin(baseTheta * 4.0 + v0 * 11.0 - timeSec * 2.2)
                        + 0.55 * Math.cos(baseTheta * 7.0 - v0 * 16.0 + timeSec * 1.5);
                float shade = MathHelper.clamp(0.5F + 0.5F * (float) (vortexWave / 1.55), 0.0F, 1.0F);

                int r = (int) MathHelper.lerp(shade, 7.0F, 62.0F);
                int g = (int) MathHelper.lerp(shade, 8.0F, 66.0F);
                int b = (int) MathHelper.lerp(shade, 11.0F, 74.0F);

                float horizonFade = 1.0F - MathHelper.clamp((v1 - 0.75F) / 0.25F, 0.0F, 1.0F);
                int alpha = MathHelper.clamp((int) (skyCover * horizonFade * 238.0F), 0, 255);

                buffer.vertex(mat, x0, y0, z0).color(r, g, b, alpha);
                buffer.vertex(mat, x1, y1, z1).color(r, g, b, alpha);
            }

            BufferRenderer.drawWithGlobalProgram(buffer.end());
        }

        matrices.pop();
    }

    /**
     * Dibuja el remolino local, la grieta diagonal que parte el cielo y la foca asomando
     * en una posición fija del cielo.
     */
    private static void renderAnchoredSkyRift(
            Tessellator tessellator,
            MatrixStack matrices,
            Vec3d cameraPos,
            float riftOpen,
            double timeSec
    ) {
        matrices.push();

        matrices.translate(
                riftWorldX - cameraPos.x,
                riftWorldY - cameraPos.y,
                riftWorldZ - cameraPos.z
        );

        // Inclinada para verse con claridad desde tierra con el rasgado diagonal característico
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(36.0F));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-12.0F));

        Matrix4f mat = matrices.peek().getPositionMatrix();

        float spanHalfWidth = 46.0F * MathHelper.clamp(riftOpen * 1.15F, 0.05F, 1.0F);
        float maxHalfHeight = 14.5F * riftOpen;

        // 1. Remolino/embudo en espiral alrededor de la grieta
        drawRiftVortex(tessellator, mat, riftOpen, timeSec);

        // 2. Halo exterior gris ceniza / negro
        drawRiftSlit(tessellator, mat, spanHalfWidth * 1.06F, maxHalfHeight * 1.85F + 2.8F,
                timeSec, 0.55F * riftOpen, 0x6B7280, 0x101216);

        // 3. Borde luminoso gris plata de la grieta
        drawRiftSlit(tessellator, mat, spanHalfWidth, maxHalfHeight + 1.45F,
                timeSec, 0.98F * riftOpen, 0xF3F4F6, 0x9CA3AF);

        // 4. Núcleo oscuro de la grieta abierta
        drawRiftSlit(tessellator, mat, spanHalfWidth * 0.96F, Math.max(0.3F, maxHalfHeight * 0.92F),
                timeSec, 0.96F * riftOpen, 0x06070A, 0x1E232C);

        // 5. Foca asomando desde el centro de la grieta (reemplazando los tentáculos)
        if (sealDynamicId != null && riftOpen > 0.10F) {
            renderSealInRift(tessellator, matrices, riftOpen, maxHalfHeight, timeSec);
        }

        // 6. Chispas / partículas oscuras y plateadas alrededor de la grieta
        renderRiftSparks(tessellator, mat, spanHalfWidth, maxHalfHeight, riftOpen, timeSec);

        matrices.pop();
    }

    private static void drawRiftVortex(Tessellator tessellator, Matrix4f mat, float riftOpen, double timeSec) {
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        int rings = 8;
        int segments = 44;
        float maxRadius = 74.0F * riftOpen;

        for (int r = 0; r < rings; r++) {
            float r0 = (r / (float) rings) * maxRadius;
            float r1 = ((r + 1) / (float) rings) * maxRadius;
            float fade = 1.0F - (r / (float) rings);
            float z0 = -2.5F * (r / (float) rings);
            float z1 = -2.5F * ((r + 1) / (float) rings);

            BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
            for (int s = 0; s <= segments; s++) {
                float a = (float) ((s / (float) segments) * Math.PI * 2.0 + timeSec * (1.2 + r * 0.16));
                float w0 = (float) Math.sin(a * 4.0 - timeSec * 2.6 + r) * 2.2F;
                float w1 = (float) Math.cos(a * 4.0 - timeSec * 2.6 + r) * 2.2F;

                float x0 = (float) Math.cos(a) * (r0 + w0);
                float y0 = (float) Math.sin(a) * (r0 + w0) * 0.72F;
                float x1 = (float) Math.cos(a) * (r1 + w1);
                float y1 = (float) Math.sin(a) * (r1 + w1) * 0.72F;

                boolean silverBand = ((r + s / 6) % 2) == 0;
                int cr = silverBand ? 96 : 10;
                int cg = silverBand ? 102 : 11;
                int cb = silverBand ? 114 : 15;
                int alpha = MathHelper.clamp((int) (fade * riftOpen * (silverBand ? 135 : 195)), 0, 255);

                buffer.vertex(mat, x0, y0, z0).color(cr, cg, cb, alpha);
                buffer.vertex(mat, x1, y1, z1).color(cr, cg, cb, (int) (alpha * 0.55F));
            }
            BufferRenderer.drawWithGlobalProgram(buffer.end());
        }
    }

    private static void drawRiftSlit(
            Tessellator tessellator,
            Matrix4f mat,
            float halfWidth,
            float halfHeight,
            double timeSec,
            float alpha,
            int centerRgb,
            int edgeRgb
    ) {
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        int segments = 44;
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);

        int cR = (centerRgb >> 16) & 0xFF;
        int cG = (centerRgb >> 8) & 0xFF;
        int cB = centerRgb & 0xFF;
        int cA = MathHelper.clamp((int) (alpha * 255.0F), 0, 255);

        int eR = (edgeRgb >> 16) & 0xFF;
        int eG = (edgeRgb >> 8) & 0xFF;
        int eB = edgeRgb & 0xFF;

        for (int i = 0; i <= segments; i++) {
            float u = (i / (float) segments) * 2.0F - 1.0F;
            float x = u * halfWidth;
            float distFromCenter = Math.abs(u);
            float taper = (float) Math.pow(Math.max(0.0F, 1.0F - distFromCenter), 0.65);

            float jag = (float) (Math.sin(u * 15.0 + timeSec * 6.5) * 2.0
                    + Math.cos(u * 29.0 - timeSec * 4.5) * 1.0) * taper;

            float localHalfH = Math.max(0.14F, halfHeight * taper);
            float topY = localHalfH + jag;
            float botY = -localHalfH + jag;

            int edgeA = MathHelper.clamp((int) (alpha * 0.45F * taper * 255.0F), 0, 255);

            buffer.vertex(mat, x, topY, -0.05F).color(eR, eG, eB, edgeA);
            buffer.vertex(mat, x, jag, 0.0F).color(cR, cG, cB, cA);
            buffer.vertex(mat, x, botY, -0.05F).color(eR, eG, eB, edgeA);
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }

    private static void renderSealInRift(
            Tessellator tessellator,
            MatrixStack matrices,
            float riftOpen,
            float maxHalfHeight,
            double timeSec
    ) {
        float peekT = MathHelper.clamp((riftOpen - 0.10F) / 0.45F, 0.0F, 1.0F);
        float smoothPeek = peekT * peekT * (3.0F - 2.0F * peekT);

        float sealSize = 12.5F + 14.5F * smoothPeek;
        float bobY = (float) Math.sin(timeSec * 3.0) * 0.9F * smoothPeek;
        float yPos = smoothPeek * 3.5F + bobY;

        matrices.push();
        matrices.translate(0.0F, yPos, 0.8F);

        Matrix4f sealMat = matrices.peek().getPositionMatrix();
        int auraAlpha = MathHelper.clamp((int) (smoothPeek * 130.0F), 0, 255);

        // Resplandor gris plata detrás de la foca dentro de la abertura
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        BufferBuilder auraBuf = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        float auraHalf = sealSize * 0.62F;
        auraBuf.vertex(sealMat, -auraHalf, -auraHalf, -0.1F).color(180, 188, 200, auraAlpha);
        auraBuf.vertex(sealMat, auraHalf, -auraHalf, -0.1F).color(180, 188, 200, auraAlpha);
        auraBuf.vertex(sealMat, auraHalf, auraHalf, -0.1F).color(180, 188, 200, auraAlpha);
        auraBuf.vertex(sealMat, -auraHalf, auraHalf, -0.1F).color(180, 188, 200, auraAlpha);
        BufferRenderer.drawWithGlobalProgram(auraBuf.end());

        // Foca texturizada asomando desde la grieta
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
        RenderSystem.setShaderTexture(0, sealDynamicId);

        int alpha = MathHelper.clamp((int) (smoothPeek * 255.0F), 0, 255);
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);

        float half = sealSize * 0.5F;
        buffer.vertex(sealMat, -half, -half, 0.0F).texture(0.0F, 1.0F).color(255, 255, 255, alpha);
        buffer.vertex(sealMat, half, -half, 0.0F).texture(1.0F, 1.0F).color(255, 255, 255, alpha);
        buffer.vertex(sealMat, half, half, 0.0F).texture(1.0F, 0.0F).color(255, 255, 255, alpha);
        buffer.vertex(sealMat, -half, half, 0.0F).texture(0.0F, 0.0F).color(255, 255, 255, alpha);

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        matrices.pop();
    }

    private static void renderRiftSparks(
            Tessellator tessellator,
            Matrix4f mat,
            float spanHalfWidth,
            float maxHalfHeight,
            float riftOpen,
            double timeSec
    ) {
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        int count = 42;
        for (int i = 0; i < count; i++) {
            double cycle = ((timeSec * (0.28 + (i % 4) * 0.08) + i * 0.37) % 1.0);
            float u = (((i * 0.61803398875F) % 1.0F) * 2.0F - 1.0F);
            float baseX = u * spanHalfWidth * 1.15F;
            float baseY = (float) Math.sin(cycle * Math.PI * 2.0 + i) * (maxHalfHeight + 9.0F);

            float px = baseX + (float) (Math.cos(timeSec * 1.7 + i) * 3.5 * cycle);
            float py = baseY + (float) (cycle * 7.5 * riftOpen);
            float sz = (0.38F + (i % 3) * 0.16F) * riftOpen;

            int a = MathHelper.clamp((int) ((1.0 - Math.abs(cycle - 0.5) * 2.0) * 230 * riftOpen), 0, 255);
            boolean silverSpark = (i % 2 == 0);
            int r = silverSpark ? 225 : 10;
            int g = silverSpark ? 230 : 11;
            int b = silverSpark ? 240 : 15;

            buffer.vertex(mat, px - sz, py - sz, 0.25F).color(r, g, b, a);
            buffer.vertex(mat, px + sz, py - sz, 0.25F).color(r, g, b, a);
            buffer.vertex(mat, px + sz, py + sz, 0.25F).color(r, g, b, a);
            buffer.vertex(mat, px - sz, py + sz, 0.25F).color(r, g, b, a);
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }

    private static NativeImage createFallbackSealImage(int size) {
        NativeImage img = new NativeImage(size, size, true);
        float c = size / 2.0F;
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float dx = (x + 0.5F - c) / c;
                float dy = (y + 0.5F - c) / c;
                float r = (float) Math.hypot(dx, dy * 1.15F);
                if (r <= 0.72F && dy <= 0.78F) {
                    int argb = (0xFF << 24) | (0x9A << 16) | (0x9E << 8) | 0xA6;
                    img.setColorArgb(x, y, argb);
                } else {
                    img.setColorArgb(x, y, 0x00000000);
                }
            }
        }
        return img;
    }
}
