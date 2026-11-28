package com.example.bossmod.client.render;

import com.example.bossmod.BossMod;
import com.example.bossmod.entity.SombraVorazEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class SombraVorazRenderer extends MobEntityRenderer<SombraVorazEntity, SombraVorazRenderState, SombraVorazModel> {

    private static final Identifier TEXTURE =
            Identifier.of(BossMod.MOD_ID, "textures/entity/sombra_voraz.png");

    public SombraVorazRenderer(EntityRendererFactory.Context context) {
        super(context, new SombraVorazModel(context.getPart(SombraVorazModel.LAYER_LOCATION)), 4.5f);
    }

    @Override
    public SombraVorazRenderState createRenderState() {
        return new SombraVorazRenderState();
    }

    @Override
    public void updateRenderState(SombraVorazEntity entity, SombraVorazRenderState state, float tickDelta) {
        super.updateRenderState(entity, state, tickDelta);
        state.phase = entity.getPhase();
        state.animState = entity.getAnimState();
        state.animTicks = entity.getAnimTicks();
        state.exhausted = entity.isExhausted();
    }

    @Override
    protected void scale(SombraVorazRenderState state, MatrixStack matrices) {
        // Escala base para alcanzar ~20 bloques de altura + crecimiento por fase
        float bossScale = 6.2f + (state.phase - 1) * 0.65f;
        matrices.scale(bossScale, bossScale, bossScale);
    }

    @Override
    public Identifier getTexture(SombraVorazRenderState state) {
        return TEXTURE;
    }
}
