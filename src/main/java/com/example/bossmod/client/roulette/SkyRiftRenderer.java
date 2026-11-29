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
import org.joml.Vector3f;

import java.io.InputStream;
import java.util.Optional;

public final class SkyRiftRenderer {

    public static final Identifier SEAL_RESOURCE_ID =
            Identifier.of(BossMod.MOD_ID, "textures/gui/foca_minecraft_2.png");

    public static final Identifier SEAL_FALLBACK_RESOURCE_ID =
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

        NativeImage sealImage = tryLoadTexture(client, SEAL_RESOURCE_ID);
        if (sealImage == null) {
            sealImage = tryLoadTexture(client, SEAL_FALLBACK_RESOURCE_ID);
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

    private static NativeImage tryLoadTexture(MinecraftClient client, Identifier id) {
        try {
            if (client.getResourceManager() != null) {
                Optional<Resource> res = client.getResourceManager().getResource(id);
                if (res.isPresent()) {
                    try (InputStream in = res.get().getInputStream()) {
                        return NativeImage.read(in);
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    /**
     * Renderiza en el cielo el vórtice negro/gris, la grieta que se abre y la foca
     * asomando desde el centro (sin tentáculos).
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
        // Colocado en la bóveda celeste frente/arriba de la cámara para verse claro en el cielo
        Vector3f skyDir = context.camera().getRotation().transform(new Vector3f(0.0F, 0.28F, -1.0F));
        Vec3d riftWorldPos = cameraPos.add(
                skyDir.x * 95.0,
                Math.max(36.0, skyDir.y * 95.0 + 26.0),
                skyDir.z * 95.0
        );
        matrices.translate(
                riftWorldPos.x - cameraPos.x,
                riftWorldPos.y - cameraPos.y,
                riftWorldPos.z - cameraPos.z
        );

        float yaw = -context.camera().getYaw();
        float pitch = context.camera().getPitch();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(yaw));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(pitch * 0.45F));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-12.0F));

        float spanHalfWidth = 36.0F * MathHelper.clamp(openAmount * 1.15F, 0.06F, 1.0F);
        float maxOpeningHalfHeight = 11.5F * openAmount;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        Matrix4f mat = matrices.peek().getPositionMatrix();
        Tessellator tessellator = Tessellator.getInstance();

        // 1. Vórtice / remolino oscuro y gris ceniza envolviendo el cielo alrededor de la grieta
        drawSkyVortex(tessellator, mat, openAmount, timeSec);

        // 2. Resplandor gris plata exterior de la rasgadura
        drawRiftBand(tessellator, mat, spanHalfWidth * 1.04F, maxOpeningHalfHeight * 1.65F + 2.4F,
                timeSec, 0.55F * openAmount, 0x9CA3AF, 0x181A1F);

        // 3. Borde luminoso gris plata / blanco grisáceo de la grieta
        drawRiftBand(tessellator, mat, spanHalfWidth, maxOpeningHalfHeight + 1.25F,
                timeSec, 0.95F * openAmount, 0xE5E7EB, 0x6B7280);

        // 4. Interior oscuro / negro profundo de la grieta abierta
        drawRiftBand(tessellator, mat, spanHalfWidth * 0.96F, Math.max(0.25F, maxOpeningHalfHeight * 0.92F),
                timeSec, 0.96F * openAmount, 0x090A0D, 0x1F242D);

        // 5. Foca asomando desde el centro de la grieta (en lugar de tentáculos)
        if (sealDynamicId != null && openAmount > 0.12F) {
            renderCenterSeal(matrices, openAmount, maxOpeningHalfHeight, timeSec);
        }

        // 6. Chispas / partículas negras y grises flotando alrededor del vórtice y la grieta
        renderSkyRiftParticles(tessellator, mat, spanHalfWidth, maxOpeningHalfHeight, openAmount, timeSec);

        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();

        matrices.pop();
    }

    private static float computeOpenAmount(float progress) {
        // Apertura rápida y llamativa al inicio, abierta durante la transición, y cierre al final
        if (progress < 0.16F) {
            float t = progress / 0.16F;
            return t * t * (3.0F - 2.0F * t);
        } else if (progress > 0.86F) {
            float t = Math.max(0.0F, (1.0F - progress) / 0.14F);
            return t * t * (3.0F - 2.0F * t);
        }
        return 1.0F;
    }

    private static void drawSkyVortex(Tessellator tessellator, Matrix4f mat, float openAmount, double timeSec) {
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        int rings = 6;
        int segments = 36;
        float maxRadius = 56.0F * openAmount;

        for (int rIdx = 0; rIdx < rings; rIdx++) {
            float r0 = (rIdx / (float) rings) * maxRadius;
            float r1 = ((rIdx + 1) / (float) rings) * maxRadius;
            float edgeFade = 1.0F - (rIdx / (float) rings);

            BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
            for (int s = 0; s <= segments; s++) {
                float a = (float) ((s / (float) segments) * Math.PI * 2.0 + timeSec * (0.9 + rIdx * 0.15));
                float swirl0 = (float) Math.sin(a * 3.0 - timeSec * 2.5 + rIdx) * 1.6F;
                float swirl1 = (float) Math.cos(a * 3.0 - timeSec * 2.5 + rIdx) * 1.6F;

                float x0 = (float) Math.cos(a) * (r0 + swirl0);
                float y0 = (float) Math.sin(a) * (r0 + swirl0) * 0.65F;
                float x1 = (float) Math.cos(a) * (r1 + swirl1);
                float y1 = (float) Math.sin(a) * (r1 + swirl1) * 0.65F;

                boolean grayBand = ((rIdx + s / 6) % 2) == 0;
                int red = grayBand ? 72 : 12;
                int green = grayBand ? 76 : 13;
                int blue = grayBand ? 84 : 17;
                int alpha = MathHelper.clamp((int) (edgeFade * openAmount * (grayBand ? 115 : 165)), 0, 255);

                buffer.vertex(mat, x0, y0, -0.3F).color(red, green, blue, alpha);
                buffer.vertex(mat, x1, y1, -0.3F).color(red, green, blue, (int) (alpha * 0.55F));
            }
            BufferRenderer.drawWithGlobalProgram(buffer.end());
        }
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
        int segments = 36;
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
            float taper = (float) Math.pow(Math.max(0.0F, 1.0F - distFromCenter), 0.68);

            float jag = (float) (Math.sin(u * 16.0 + timeSec * 6.0) * 1.75
                    + Math.cos(u * 29.0 - timeSec * 4.2) * 0.85) * taper;

            float localHalfH = Math.max(0.14F, halfHeight * taper);
            float topY = localHalfH + jag;
            float botY = -localHalfH + jag;

            int edgeA = MathHelper.clamp((int) (alpha * 0.42F * taper * 255.0F), 0, 255);

            buffer.vertex(mat, x, topY, -0.05F).color(eR, eG, eB, edgeA);
            buffer.vertex(mat, x, jag, 0.0F).color(cR, cG, cB, cA);
            buffer.vertex(mat, x, botY, -0.05F).color(eR, eG, eB, edgeA);
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());
    }

    private static void renderCenterSeal(
            MatrixStack matrices,
            float openAmount,
            float maxOpeningHalfHeight,
            double timeSec
    ) {
        float peekFactor = MathHelper.clamp((openAmount - 0.12F) / 0.55F, 0.0F, 1.0F);
        float smoothPeek = peekFactor * peekFactor * (3.0F - 2.0F * peekFactor);

        float sealSize = 7.5F + 11.5F * smoothPeek;
        float bob = (float) Math.sin(timeSec * 3.0) * 0.65F * smoothPeek;
        float yOffset = -maxOpeningHalfHeight * 0.25F + (smoothPeek * 3.8F) + bob;

        matrices.push();
        matrices.translate(0.0F, yOffset, 0.45F);

        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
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
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        int count = 36;
        for (int i = 0; i < count; i++) {
            double cycle = ((timeSec * (0.28 + (i % 4) * 0.08) + i * 0.37) % 1.0);
            float u = (((i * 0.61803398875F) % 1.0F) * 2.0F - 1.0F);
            float baseX = u * spanHalfWidth * 1.1F;
            float baseY = (float) Math.sin(cycle * Math.PI * 2.0 + i) * (maxOpeningHalfHeight + 8.0F);

            float px = baseX + (float) (Math.cos(timeSec * 1.7 + i) * 3.2 * cycle);
            float py = baseY + (float) (cycle * 6.5 * openAmount);
            float sz = (0.35F + (i % 3) * 0.16F) * openAmount;

            int a = MathHelper.clamp((int) ((1.0 - Math.abs(cycle - 0.5) * 2.0) * 225 * openAmount), 0, 255);
            boolean graySpark = (i % 2 == 0);
            int r = graySpark ? 210 : 12;
            int g = graySpark ? 216 : 13;
            int b = graySpark ? 226 : 16;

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
