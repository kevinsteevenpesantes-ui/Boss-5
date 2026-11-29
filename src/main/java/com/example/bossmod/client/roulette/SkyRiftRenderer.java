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

    private SkyRiftRenderer() {
    }

    private static void ensureSealTexture(MinecraftClient client) {
        if (sealInitialized) {
            return;
        }
        if (client == null || client.getTextureManager() == null) {
            return;
        }

        NativeImage sealImage = loadSealImage(client);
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

    private static NativeImage loadSealImage(MinecraftClient client) {
        try {
            if (client.getResourceManager() != null) {
                Optional<Resource> res = client.getResourceManager().getResource(SEAL_TEXTURE_ID);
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
     * Renderiza el domo/remolino oscuro en el cielo, la grieta celeste que se abre y cierra,
     * y la foca asomando desde el centro de la grieta en lugar de los tentáculos.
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
        float domeCoverage = computeDomeCoverage(progress);
        float riftOpen = computeRiftOpen(progress);

        if (domeCoverage <= 0.005F && riftOpen <= 0.005F) {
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

        // 1. Manto / remolino en espiral que cubre el cielo como en el video (en negro y gris)
        if (domeCoverage > 0.005F) {
            renderSkyVortexDome(tessellator, matrices, cameraPos, domeCoverage, timeSec);
        }

        // 2. Grieta rasgada en el cielo + foca asomando en el centro (sin tentáculos)
        if (riftOpen > 0.005F) {
            renderSkyRiftAndSeal(tessellator, matrices, cameraPos, riftOpen, timeSec);
        }

        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    /**
     * Expansión rápida de la cobertura del cielo al inicio, sostenida durante el evento
     * y retirada al final cuando se cierra.
     */
    private static float computeDomeCoverage(float progress) {
        if (progress < 0.12F) {
            float t = progress / 0.12F;
            return 1.0F - (float) Math.pow(1.0F - t, 2.4);
        } else if (progress > 0.88F) {
            float t = Math.max(0.0F, (1.0F - progress) / 0.12F);
            return t * t * (3.0F - 2.0F * t);
        }
        return 1.0F;
    }

    /**
     * Apertura progresiva de la grieta en el cielo y cierre hacia el final.
     */
    private static float computeRiftOpen(float progress) {
        if (progress < 0.04F) {
            return 0.0F;
        } else if (progress < 0.20F) {
            float t = (progress - 0.04F) / 0.16F;
            return t * t * (3.0F - 2.0F * t);
        } else if (progress > 0.87F) {
            float t = Math.max(0.0F, (1.0F - progress) / 0.13F);
            return t * t * (3.0F - 2.0F * t);
        }
        return 1.0F;
    }

    /**
     * Dibuja un domo celeste alrededor de la cámara con remolino en espiral negro y gris ceniza
     * que cubre progresivamente la bóveda celeste.
     */
    private static void renderSkyVortexDome(
            Tessellator tessellator,
            MatrixStack matrices,
            Vec3d cameraPos,
            float domeCoverage,
            double timeSec
    ) {
        matrices.push();
        matrices.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);

        Matrix4f mat = matrices.peek().getPositionMatrix();
        float radius = 150.0F;
        int rings = 18;
        int sectors = 56;

        // El remolino cubre desde el cenit hacia el horizonte conforme crece domeCoverage
        float maxPolarAngle = MathHelper.lerp(domeCoverage, (float) (Math.PI * 0.18), (float) (Math.PI * 0.72));

        for (int i = 0; i < rings; i++) {
            float v0 = i / (float) rings;
            float v1 = (i + 1) / (float) rings;

            float phi0 = v0 * maxPolarAngle;
            float phi1 = v1 * maxPolarAngle;

            float sinPhi0 = (float) Math.sin(phi0);
            float cosPhi0 = (float) Math.cos(phi0);
            float sinPhi1 = (float) Math.sin(phi1);
            float cosPhi1 = (float) Math.cos(phi1);

            BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);

            for (int j = 0; j <= sectors; j++) {
                float u = j / (float) sectors;
                float baseTheta = (float) (u * Math.PI * 2.0);

                // Torsión en espiral alrededor del eje celeste
                float spiralTwist = (float) (timeSec * 0.85 - v0 * 5.2 + Math.sin(baseTheta * 3.0 - timeSec * 1.3) * 0.14);
                float theta = baseTheta + spiralTwist;

                float x0 = (float) (cameraPos.x + radius * sinPhi0 * Math.cos(theta));
                float y0 = (float) (cameraPos.y + radius * cosPhi0);
                float z0 = (float) (cameraPos.z + radius * sinPhi0 * Math.sin(theta));

                float x1 = (float) (cameraPos.x + radius * sinPhi1 * Math.cos(theta));
                float y1 = (float) (cameraPos.y + radius * cosPhi1);
                float z1 = (float) (cameraPos.z + radius * sinPhi1 * Math.sin(theta));

                // Bandas de remolino en negro profundo y gris plateado/ceniza
                double vortexWave = Math.sin(baseTheta * 4.0 + v0 * 11.0 - timeSec * 2.1)
                        + 0.55 * Math.cos(baseTheta * 7.0 - v0 * 16.0 + timeSec * 1.5);
                float bandFactor = MathHelper.clamp(0.5F + 0.5F * (float) (vortexWave / 1.55), 0.0F, 1.0F);

                int r = (int) MathHelper.lerp(bandFactor, 7.0F, 64.0F);
                int g = (int) MathHelper.lerp(bandFactor, 8.0F, 68.0F);
                int b = (int) MathHelper.lerp(bandFactor, 11.0F, 76.0F);

                // Suavizado cerca del borde inferior del domo para fundirse con el horizonte
                float edgeSoftness = 1.0F - MathHelper.clamp((v1 - 0.75F) / 0.25F, 0.0F, 1.0F);
                int alpha = MathHelper.clamp((int) (domeCoverage * edgeSoftness * 235.0F), 0, 255);

                buffer.vertex(mat, x0, y0, z0).color(r, g, b, alpha);
                buffer.vertex(mat, x1, y1, z1).color(r, g, b, alpha);
            }

            BufferRenderer.drawWithGlobalProgram(buffer.end());
        }

        matrices.pop();
    }

    /**
     * Dibuja la grieta diagonal anclada en el cielo (en coordenadas del mundo, como en el video),
     * el vórtice concentrado detrás de ella y la foca asomando desde el centro.
     */
    private static void renderSkyRiftAndSeal(
            Tessellator tessellator,
            MatrixStack matrices,
            Vec3d cameraPos,
            float riftOpen,
            double timeSec
    ) {
        matrices.push();

        // Posición fija en el cielo del mundo (a ~115 bloques de altura y desplazada al norte/arriba)
        // para que al girar la cámara la grieta permanezca en el cielo como un fenómeno real
        double driftX = Math.sin(timeSec * 0.25) * 4.0;
        Vec3d skyRiftWorldPos = new Vec3d(cameraPos.x + driftX, 118.0, cameraPos.z - 85.0);

        matrices.translate(
                skyRiftWorldPos.x - cameraPos.x,
                skyRiftWorldPos.y - cameraPos.y,
                skyRiftWorldPos.z - cameraPos.z
        );

        // Orientada ligeramente hacia abajo/frente para ser visible desde tierra y con inclinación diagonal
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(32.0F));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-14.0F));

        Matrix4f mat = matrices.peek().getPositionMatrix();

        float spanHalfWidth = 46.0F * MathHelper.clamp(riftOpen * 1.15F, 0.04F, 1.0F);
        float maxHalfHeight = 13.0F * riftOpen;

        // 1. Remolino en espiral alrededor de la grieta
        drawRiftSwirl(tessellator, mat, riftOpen, timeSec);

        // 2. Halo exterior gris ceniza / negro
        drawRiftSlit(tessellator, mat, spanHalfWidth * 1.06F, maxHalfHeight * 1.9F + 2.8F,
                timeSec, 0.55F * riftOpen, 0x6B7280, 0x111318);

        // 3. Borde luminoso gris plata / blanco grisáceo donde se parte el cielo
        drawRiftSlit(tessellator, mat, spanHalfWidth, maxHalfHeight + 1.4F,
                timeSec, 0.98F * riftOpen, 0xF9FAFB, 0x9CA3AF);

        // 4. Núcleo oscuro de la grieta abierta
        drawRiftSlit(tessellator, mat, spanHalfWidth * 0.96F, Math.max(0.25F, maxHalfHeight * 0.94F),
                timeSec, 0.98F * riftOpen, 0x06070A, 0x1E232C);

        // 5. Foca asomando desde el centro de la grieta abierta (reemplazando los tentáculos)
        if (sealDynamicId != null && riftOpen > 0.14F) {
            renderPeekingSeal(matrices, riftOpen, maxHalfHeight, timeSec);
        }

        // 6. Chispas / partículas oscuras y plateadas flotando en el cielo alrededor de la grieta
        renderRiftSparks(tessellator, mat, spanHalfWidth, maxHalfHeight, riftOpen, timeSec);

        matrices.pop();
    }

    private static void drawRiftSwirl(Tessellator tessellator, Matrix4f mat, float riftOpen, double timeSec) {
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);
        int rings = 7;
        int segments = 40;
        float maxRadius = 68.0F * riftOpen;

        for (int r = 0; r < rings; r++) {
            float r0 = (r / (float) rings) * maxRadius;
            float r1 = ((r + 1) / (float) rings) * maxRadius;
            float fade = 1.0F - (r / (float) rings);

            BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
            for (int s = 0; s <= segments; s++) {
                float a = (float) ((s / (float) segments) * Math.PI * 2.0 + timeSec * (1.15 + r * 0.16));
                float wave0 = (float) Math.sin(a * 4.0 - timeSec * 2.7 + r) * 2.0F;
                float wave1 = (float) Math.cos(a * 4.0 - timeSec * 2.7 + r) * 2.0F;

                float x0 = (float) Math.cos(a) * (r0 + wave0);
                float y0 = (float) Math.sin(a) * (r0 + wave0) * 0.72F;
                float x1 = (float) Math.cos(a) * (r1 + wave1);
                float y1 = (float) Math.sin(a) * (r1 + wave1) * 0.72F;

                boolean silverBand = ((r + s / 6) % 2) == 0;
                int cr = silverBand ? 92 : 12;
                int cg = silverBand ? 98 : 13;
                int cb = silverBand ? 110 : 17;
                int alpha = MathHelper.clamp((int) (fade * riftOpen * (silverBand ? 125 : 185)), 0, 255);

                buffer.vertex(mat, x0, y0, -0.35F).color(cr, cg, cb, alpha);
                buffer.vertex(mat, x1, y1, -0.35F).color(cr, cg, cb, (int) (alpha * 0.5F));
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

    private static void renderPeekingSeal(
            MatrixStack matrices,
            float riftOpen,
            float maxHalfHeight,
            double timeSec
    ) {
        float peekT = MathHelper.clamp((riftOpen - 0.14F) / 0.55F, 0.0F, 1.0F);
        float smoothPeek = peekT * peekT * (3.0F - 2.0F * peekT);

        float sealSize = 9.0F + 13.0F * smoothPeek;
        float bobY = (float) Math.sin(timeSec * 3.0) * 0.8F * smoothPeek;
        float yPos = -maxHalfHeight * 0.15F + smoothPeek * 4.5F + bobY;

        matrices.push();
        matrices.translate(0.0F, yPos, 0.5F);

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
