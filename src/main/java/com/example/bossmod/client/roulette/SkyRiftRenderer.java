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

    public static final Identifier SEAL_PRIMARY_ID =
            Identifier.of(BossMod.MOD_ID, "textures/gui/foca_minecraft.png");

    public static final Identifier SEAL_SECONDARY_ID =
            Identifier.of(BossMod.MOD_ID, "textures/gui/foca_minecraft_2.png");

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

        NativeImage sealImage = tryLoadTexture(client, SEAL_PRIMARY_ID);
        if (sealImage == null) {
            sealImage = tryLoadTexture(client, SEAL_SECONDARY_ID);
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
     * Renderiza la cobertura/remolino del cielo, la grieta que parte el cielo
     * y la foca asomando desde el centro (reemplazando los tentáculos).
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

        float progress = MathHelper.clamp(RouletteClientState.getNightRiftProgress(), 0.0F, 1.0F);
        float coverAmount = computeSkyCoverAmount(progress);
        float openAmount = computeRiftOpenAmount(progress);

        if (coverAmount <= 0.005F && openAmount <= 0.005F) {
            return;
        }

        MatrixStack matrices = context.matrixStack();
        if (matrices == null) {
            return;
        }

        double timeSec = System.nanoTime() / 1_000_000_000.0;
        Vec3d cameraPos = context.camera().getPos();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        Tessellator tessellator = Tessellator.getInstance();

        // 1. Manto / cúpula que va cubriendo el cielo con remolino oscuro y gris ceniza
        if (coverAmount > 0.005F) {
            renderSkyCoveringDome(tessellator, matrices, cameraPos, coverAmount, timeSec);
        }

        // 2. Grieta celeste que parte el cielo y foca asomando en su interior
        if (openAmount > 0.005F) {
            renderSkyRiftAndSeal(tessellator, matrices, context, cameraPos, openAmount, timeSec);
        }

        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    /**
     * Cubre progresivamente el cielo al inicio (0.0 -> 0.14) y lo libera al final (0.86 -> 1.0).
     */
    private static float computeSkyCoverAmount(float progress) {
        if (progress < 0.14F) {
            float t = progress / 0.14F;
            return t * t * (3.0F - 2.0F * t);
        } else if (progress > 0.86F) {
            float t = Math.max(0.0F, (1.0F - progress) / 0.14F);
            return t * t * (3.0F - 2.0F * t);
        }
        return 1.0F;
    }

    /**
     * Rasga y abre la grieta en el cielo tras iniciar la cobertura, y la cierra al final.
     */
    private static float computeRiftOpenAmount(float progress) {
        if (progress < 0.06F) {
            return 0.0F;
        } else if (progress < 0.22F) {
            float t = (progress - 0.06F) / 0.16F;
            return t * t * (3.0F - 2.0F * t);
        } else if (progress > 0.85F) {
            float t = Math.max(0.0F, (1.0F - progress) / 0.15F);
            return t * t * (3.0F - 2.0F * t);
        }
        return 1.0F;
    }

    /**
     * Dibuja un domo en espiral alrededor de la cámara para cubrir el cielo y el horizonte
     * en tonos negros y grises oscuros con bandas en movimiento.
     */
    private static void renderSkyCoveringDome(
            Tessellator tessellator,
            MatrixStack matrices,
            Vec3d cameraPos,
            float coverAmount,
            double timeSec
    ) {
        matrices.push();
        matrices.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);

        Matrix4f mat = matrices.peek().getPositionMatrix();
        float radius = 145.0F;
        int rings = 14;
        int sectors = 48;

        for (int i = 0; i < rings; i++) {
            float v0 = i / (float) rings;
            float v1 = (i + 1) / (float) rings;

            // Cubre desde arriba hacia el horizonte conforme crece coverAmount
            float maxPhi = MathHelper.lerp(coverAmount, (float) (Math.PI * 0.22), (float) (Math.PI * 0.68));
            float phi0 = v0 * maxPhi;
            float phi1 = v1 * maxPhi;

            float sinPhi0 = (float) Math.sin(phi0);
            float cosPhi0 = (float) Math.cos(phi0);
            float sinPhi1 = (float) Math.sin(phi1);
            float cosPhi1 = (float) Math.cos(phi1);

            BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);

            for (int j = 0; j <= sectors; j++) {
                float u = j / (float) sectors;
                float theta = (float) (u * Math.PI * 2.0);

                float swirl = (float) Math.sin(theta * 4.0 - timeSec * 1.4 + v0 * 7.0) * 0.06F
                        + (float) Math.cos(theta * 7.0 + timeSec * 0.9 - v1 * 11.0) * 0.04F;

                float x0 = (float) (cameraPos.x + radius * sinPhi0 * Math.cos(theta + swirl));
                float y0 = (float) (cameraPos.y + radius * cosPhi0);
                float z0 = (float) (cameraPos.z + radius * sinPhi0 * Math.sin(theta + swirl));

                float x1 = (float) (cameraPos.x + radius * sinPhi1 * Math.cos(theta + swirl));
                float y1 = (float) (cameraPos.y + radius * cosPhi1);
                float z1 = (float) (cameraPos.z + radius * sinPhi1 * Math.sin(theta + swirl));

                // Bandas de remolino oscuro y gris ceniza para dar textura de nubes/espiral en el cielo
                double wave = Math.sin(theta * 3.0 + v0 * 9.0 - timeSec * 1.8)
                        + 0.5 * Math.cos(theta * 6.0 - v0 * 14.0 + timeSec * 1.2);
                float shade = MathHelper.clamp(0.5F + 0.5F * (float) (wave / 1.5), 0.0F, 1.0F);

                int r = (int) MathHelper.lerp(shade, 8.0F, 52.0F);
                int g = (int) MathHelper.lerp(shade, 9.0F, 55.0F);
                int b = (int) MathHelper.lerp(shade, 12.0F, 62.0F);

                // Se desvanece suavemente cerca del horizonte inferior para integrarse con la niebla
                float horizonFade = 1.0F - MathHelper.clamp((v1 - 0.72F) / 0.28F, 0.0F, 1.0F);
                int alpha = MathHelper.clamp((int) (coverAmount * horizonFade * 225.0F), 0, 255);

                buffer.vertex(mat, x0, y0, z0).color(r, g, b, alpha);
                buffer.vertex(mat, x1, y1, z1).color(r, g, b, alpha);
            }

            BufferRenderer.drawWithGlobalProgram(buffer.end());
        }

        matrices.pop();
    }

    /**
     * Renderiza la grieta diagonal que parte el cielo, el remolino local alrededor de la rasgadura,
     * la foca asomando desde el centro y las partículas flotantes.
     */
    private static void renderSkyRiftAndSeal(
            Tessellator tessellator,
            MatrixStack matrices,
            WorldRenderContext context,
            Vec3d cameraPos,
            float openAmount,
            double timeSec
    ) {
        matrices.push();

        // Posicionada alta en el cielo frente al jugador
        Vector3f forward = context.camera().getRotation().transform(new Vector3f(0.0F, 0.36F, -1.0F));
        Vec3d riftWorldPos = cameraPos.add(
                forward.x * 105.0,
                Math.max(42.0, forward.y * 105.0 + 30.0),
                forward.z * 105.0
        );
        matrices.translate(
                riftWorldPos.x - cameraPos.x,
                riftWorldPos.y - cameraPos.y,
                riftWorldPos.z - cameraPos.z
        );

        float yaw = -context.camera().getYaw();
        float pitch = context.camera().getPitch();
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(yaw));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(pitch * 0.4F));
        // Inclinación diagonal similar a la rasgadura del video
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-14.0F));

        Matrix4f mat = matrices.peek().getPositionMatrix();

        float spanHalfWidth = 42.0F * MathHelper.clamp(openAmount * 1.15F, 0.05F, 1.0F);
        float maxHalfHeight = 12.5F * openAmount;

        // Remolino oscuro concentrado detrás de la grieta
        drawLocalSwirl(tessellator, mat, openAmount, timeSec);

        // Resplandor exterior gris ceniza / negro
        drawRiftBand(tessellator, mat, spanHalfWidth * 1.08F, maxHalfHeight * 1.85F + 2.6F,
                timeSec, 0.55F * openAmount, 0x6B7280, 0x101216);

        // Borde brillante gris plata / blanco grisáceo donde se parte el cielo
        drawRiftBand(tessellator, mat, spanHalfWidth, maxHalfHeight + 1.35F,
                timeSec, 0.96F * openAmount, 0xF3F4F6, 0x9CA3AF);

        // Interior oscuro de la grieta abierta
        drawRiftBand(tessellator, mat, spanHalfWidth * 0.97F, Math.max(0.25F, maxHalfHeight * 0.95F),
                timeSec, 0.97F * openAmount, 0x07080B, 0x1E222A);

        // Foca asomando desde dentro de la grieta en lugar de tentáculos
        if (sealDynamicId != null && openAmount > 0.15F) {
            renderPeekingSeal(matrices, openAmount, maxHalfHeight, timeSec);
        }

        // Chispas / partículas oscuras y plateadas alrededor de la grieta
        renderRiftParticles(tessellator, mat, spanHalfWidth, maxHalfHeight, openAmount, timeSec);

        matrices.pop();
    }

    private static void drawLocalSwirl(Tessellator tessellator, Matrix4f mat, float openAmount, double timeSec) {
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        int rings = 6;
        int segments = 36;
        float maxRadius = 64.0F * openAmount;

        for (int r = 0; r < rings; r++) {
            float r0 = (r / (float) rings) * maxRadius;
            float r1 = ((r + 1) / (float) rings) * maxRadius;
            float fade = 1.0F - (r / (float) rings);

            BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
            for (int s = 0; s <= segments; s++) {
                float a = (float) ((s / (float) segments) * Math.PI * 2.0 + timeSec * (1.1 + r * 0.18));
                float ripple0 = (float) Math.sin(a * 4.0 - timeSec * 2.6 + r) * 1.8F;
                float ripple1 = (float) Math.cos(a * 4.0 - timeSec * 2.6 + r) * 1.8F;

                float x0 = (float) Math.cos(a) * (r0 + ripple0);
                float y0 = (float) Math.sin(a) * (r0 + ripple0) * 0.72F;
                float x1 = (float) Math.cos(a) * (r1 + ripple1);
                float y1 = (float) Math.sin(a) * (r1 + ripple1) * 0.72F;

                boolean silverWisp = ((r + s / 6) % 2) == 0;
                int cr = silverWisp ? 88 : 14;
                int cg = silverWisp ? 94 : 15;
                int cb = silverWisp ? 105 : 20;
                int alpha = MathHelper.clamp((int) (fade * openAmount * (silverWisp ? 120 : 175)), 0, 255);

                buffer.vertex(mat, x0, y0, -0.35F).color(cr, cg, cb, alpha);
                buffer.vertex(mat, x1, y1, -0.35F).color(cr, cg, cb, (int) (alpha * 0.5F));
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
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        int segments = 40;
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

            float jag = (float) (Math.sin(u * 15.0 + timeSec * 6.5) * 1.9
                    + Math.cos(u * 28.0 - timeSec * 4.5) * 0.95) * taper;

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

    private static void renderPeekingSeal(
            MatrixStack matrices,
            float openAmount,
            float maxHalfHeight,
            double timeSec
    ) {
        float peekT = MathHelper.clamp((openAmount - 0.15F) / 0.55F, 0.0F, 1.0F);
        float smoothPeek = peekT * peekT * (3.0F - 2.0F * peekT);

        float sealSize = 8.0F + 12.0F * smoothPeek;
        float bobY = (float) Math.sin(timeSec * 3.1) * 0.7F * smoothPeek;
        float yPos = -maxHalfHeight * 0.2F + smoothPeek * 4.2F + bobY;

        matrices.push();
        matrices.translate(0.0F, yPos, 0.45F);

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

    private static void renderRiftParticles(
            Tessellator tessellator,
            Matrix4f mat,
            float spanHalfWidth,
            float maxHalfHeight,
            float openAmount,
            double timeSec
    ) {
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        int count = 40;
        for (int i = 0; i < count; i++) {
            double cycle = ((timeSec * (0.28 + (i % 4) * 0.08) + i * 0.37) % 1.0);
            float u = (((i * 0.61803398875F) % 1.0F) * 2.0F - 1.0F);
            float baseX = u * spanHalfWidth * 1.12F;
            float baseY = (float) Math.sin(cycle * Math.PI * 2.0 + i) * (maxHalfHeight + 8.5F);

            float px = baseX + (float) (Math.cos(timeSec * 1.7 + i) * 3.4 * cycle);
            float py = baseY + (float) (cycle * 7.0 * openAmount);
            float sz = (0.35F + (i % 3) * 0.16F) * openAmount;

            int a = MathHelper.clamp((int) ((1.0 - Math.abs(cycle - 0.5) * 2.0) * 225 * openAmount), 0, 255);
            boolean silverSpark = (i % 2 == 0);
            int r = silverSpark ? 220 : 12;
            int g = silverSpark ? 226 : 13;
            int b = silverSpark ? 236 : 16;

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
