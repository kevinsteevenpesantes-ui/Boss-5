package com.example.bossmod.client.render;

import com.example.bossmod.BossMod;
import com.example.bossmod.entity.MiniBossOscuroEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.util.Identifier;

public class MiniBossOscuroRenderer
        extends MobEntityRenderer<MiniBossOscuroEntity, LivingEntityRenderState, BipedEntityModel<LivingEntityRenderState>> {

    private static final Identifier TEXTURE =
            Identifier.of(BossMod.MOD_ID, "textures/entity/mini_boss_oscuro.png");

    public MiniBossOscuroRenderer(EntityRendererFactory.Context context) {
        super(
                context,
                new BipedEntityModel<>(context.getPart(EntityModelLayers.PLAYER)),
                0.7F
        );
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public Identifier getTexture(LivingEntityRenderState state) {
        return TEXTURE;
    }
}
