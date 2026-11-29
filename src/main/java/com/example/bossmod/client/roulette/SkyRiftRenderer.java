package com.example.bossmod.client.roulette;

import com.example.bossmod.BossMod;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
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

    public static final Identifier SEAL_RESOURCE_ID =
            Identifier.of(BossMod.MOD_ID, "textures/gui/foca_minecraft.png");

    private static Identifier sealDynamicId = null;
    private static boolean sealInitialized = false;

    private SkyRiftRenderer() {
    }

    private static void ensureSealTexture(MinecraftClient client) {
        if (sealInitialized) {
            return;
        }
        if (client == null || client.getTextureManager() == null) {
            return;
        }

        NativeImage sealImage = null;
        try {
            if (client.getResourceManager() != null) {
                Optional<Resource> res = client.getResourceManager().getResource(SEAL_RESOURCE_ID);
                if (res.isPresent()) {
                    try (InputStream in = res.get().getInputStream()) {
                        sealImage = NativeImage.read(in);
                    }
                }
            }
        } catch (Exception ignored) {
        }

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
     * Renderiza la grieta en el cielo 3D, la abertura progresiva y la foca asomando.
     */
    public static void renderInSky(WorldRenderContext context) {
        if (!RouletteClientState.isNightRiftActive()) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null || client.world == null) {
            return;
        }

        ensureSealTexture(client);

        float progress = RouletteClientState.getNightRiftProgress();
        // Comienza cerrada (0.0), se abre progresivamente y cierra suavemente al final
        float openAmount = computeOpenAmount(progress);
        if (openAmount <= 0.005F) {
            return;
        }

        double timeSec = System.nanoTime() / 1_000_000_000.0;
        MatrixStack matrices = context.matrixStack();
        if (matrices == null) {
            return;
        }

        Vec3d cameraPos = context.camera().getPos();

        matrices.push();
        // Posicionamos la grieta alta en el cielo, orientada hacia la camara para verse en la boveda celeste
        Vec3d skyDir = context.camera().getRotation().transform(new org.joml.Vector3f(0.0F, 0.42F, -1.0F));
        Vec3d riftWorldPos = cameraPos.add(
                skyDir.x * 110.0,
                Math.max(45.0, skyDir.y * 110.0 + 38.0),
                skyDir.z * 110.0
        );
        matrices.translate(
                riftWorldPos.x - cameraPos.x,
                riftWorldPos.y - cameraPos.y,
                riftWorldPos.z - cameraPos.z
        );

        // Orientar hacia la camara con leve inclinacion diagonal como una rasgadura celeste
        float yaw = -context.camera().getYaw();
        float pitch = context.camera().getPitch();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(yaw));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(pitch * 0.5F));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-18.0F));

        float spanHalfWidth = 34.0F * MathHelper.clamp(openAmount * 1.15F, 0.05F, 1.0F);
        float maxOpeningHalfHeight = 9.5F * openAmount;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);

        Matrix4f mat = matrices.peek().getPositionMatrix();
        Tessellator tessellator = Tessellator.getInstance();

        // 1. Halo gris ceniza / negro alrededor de la grieta en el cielo
        drawRiftBand(tessellator, mat, spanHalfWidth * 1.06F, maxOpeningHalfHeight * 2.4F + 2.2F,
                timeSec, 0.34F * openAmount, 0x3A3E46, 0x101114);

        // 2. Borde gris plata brillante de la rasgadura
        drawRiftBand(tessellator, mat, spanHalfWidth, maxOpeningHalfHeight + 1.15F,
                timeSec, 0.92F * openAmount, 0xCFD5DF, 0x6B7280);

        // 3. Nucleo negro abismal de la grieta abierta
        drawRiftBand(tessellator, mat, spanHalfWidth * 0.98F, Math.max(0.22F, maxOpeningHalfHeight),
                timeSec, 0.98F * openAmount, 0x050608, 0x0E1014);

        // 4. Foca asomando desde el interior de la grieta cuando empieza a abrirse
        if (sealDynamicId != null && openAmount > 0.14F) {
            renderPeekingSeal(matrices, openAmount, maxOpeningHalfHeight, timeSec);
        }

        // 5. Particulas negras y grises flotando alrededor de la grieta celeste
        renderSkyRiftParticles(tessellator, mat, spanHalfWidth, maxOpeningHalfHeight, openAmount, timeSec);

        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();

        matrices.pop();
    }

    private static float computeOpenAmount(float progress) {
        if (progress < 0.25F) {
            float t = progress / 0.25F;
            return t * t * (3.0F - 2.0F * t);
        } else if (progress > 0.85F) {
            float t = Math.max(0.0F, (1.0F - progress) / 0.15F);
            return t * t * (3.0F - 2.0F * t);
        }
        return 1.0F;
    }

    private static void drawRiftBand(
            Tessellator tessellator,
            Matrix4f mat,
            float halfWidth,
            float halfHeight,
            double timeSec,
            float alpha,
            int centerRgb,
            int edgeRgb
    ) {
        int segments = 32;
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);

        int cR = (centerRgb >> 16) & 0xFF;
        int cG = (centerRgb >> 8) & 0xFF;
        int cB = centerRgb & 0xFF;
        int cA = MathHelper.clamp((int) (alpha * 255.0F), 0, 255);

        int eR = (edgeRgb >> 16) & 0xFF;
        int eG = (edgeRgb >> 8) & 0xFF;
        int eB = edgeRgb & 0xFF;

        for (int i = 0; i <= segments; i++) {
            float u = (i / (float) segments) * 2.0F - 1.0F; // -1 a +1
            float x = u * halfWidth;
            float distFromCenter = Math.abs(u);
            float taper = (float) Math.pow(Math.max(0.0F, 1.0F - distFromCenter), 0.72);

            float jag = (float) (Math.sin(u * 14.0 + timeSec * 5.5) * 1.45
                    + Math.cos(u * 27.0 - timeSec * 3.8) * 0.75) * taper;

            float localHalfH = Math.max(0.12F, halfHeight * taper);
            float topY = localHalfH + jag;
            float botY = -localHalfH + jag;

            int edgeA = MathHelper.clamp((int) (alpha * 0.35F * taper * 255.0F), 0, 255);

            buffer.vertex(mat, x, topY, -0.05F).color(eR, eG, eB, edgeA);
            buffer.vertex(mat, x, jag, 0.0F).color(cR, cG, cB, cA);
            buffer.vertex(mat, x, botY, -0.05F).color(eR, eG, eB, edgeA);
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }

    private static void renderPeekingSeal(MatrixStack matrices, float openAmount, float maxOpeningHalfHeight, double timeSec) {
        // La foca emerge hacia adelante y hacia arriba desde la abertura de la grieta
        float peekFactor = MathHelper.clamp((openAmount - 0.14F) / 0.65F, 0.0F, 1.0F);
        float smoothPeek = peekFactor * peekFactor * (3.0F - 2.0F * peekFactor);

        float sealSize = 5.5F + 8.5F * smoothPeek;
        float bob = (float) Math.sin(timeSec * 3.2) * 0.45F * smoothPeek;
        float yOffset = -maxOpeningHalfHeight * 0.35F + (smoothPeek * 3.2F) + bob;

        matrices.push();
        matrices.translate(0.0F, yOffset, 0.35F);

        RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
        RenderSystem.setShaderTexture(0, sealDynamicId);

        int alpha = MathHelper.clamp((int) (smoothPeek * 255.0F), 0, 255);
        Matrix4f mat = matrices.peek().getPositionMatrix();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);

        float half = sealSize * 0.5F;
        buffer.vertex(mat, -half, -half, 0.0F).texture(0.0F, 1.0F).color(255, 255, 255, alpha);
        buffer.vertex(mat, half, -half, 0.0F).texture(1.0F, 1.0F).color(255, 255, 255, alpha);
        buffer.vertex(mat, half, half, 0.0F).texture(1.0F, 0.0F).color(255, 255, 255, alpha);
        buffer.vertex(mat, -half, half, 0.0F).texture(0.0F, 0.0F).color(255, 255, 255, alpha);

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        matrices.pop();
    }

    private static void renderSkyRiftParticles(
            Tessellator tessellator,
            Matrix4f mat,
            float spanHalfWidth,
            float maxOpeningHalfHeight,
            float openAmount,
            double timeSec
    ) {
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        int count = 28;
        for (int i = 0; i < count; i++) {
            double cycle = ((timeSec * (0.25 + (i % 4) * 0.07) + i * 0.37) % 1.0);
            float u = (((i * 0.61803398875) % 1.0) * 2.0F - 1.0F);
            float baseX = u * spanHalfWidth * 0.9F;
            float baseY = (float) Math.sin(cycle * Math.PI * 2.0 + i) * (maxOpeningHalfHeight + 4.5F);

            float px = baseX + (float) (Math.cos(timeSec * 1.6 + i) * 2.2 * cycle);
            float py = baseY + (float) (cycle * 5.0 * openAmount);
            float sz = (0.28F + (i % 3) * 0.14F) * openAmount;

            int a = MathHelper.clamp((int) ((1.0 - Math.abs(cycle - 0.5) * 2.0) * 210 * openAmount), 0, 255);
            boolean graySpark = (i % 2 == 0);
            int r = graySpark ? 195 : 14;
            int g = graySpark ? 202 : 15;
            int b = graySpark ? 214 : 20;

            buffer.vertex(mat, px - sz, py - sz, 0.2F).color(r, g, b, a);
            buffer.vertex(mat, px + sz, py - sz, 0.2F).color(r, g, b, a);
            buffer.vertex(mat, px + sz, py + sz, 0.2F).color(r, g, b, a);
            buffer.vertex(mat, px - sz, py + sz, 0.2F).color(r, g, b, a);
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
