package com.example.bossmod.client.render;

import com.example.bossmod.BossMod;
import com.example.bossmod.entity.CobblestoneSpiderEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.util.Identifier;

public class CobblestoneSpiderRenderer
        extends MobEntityRenderer<CobblestoneSpiderEntity, LivingEntityRenderState, CobblestoneSpiderModel> {

    private static final Identifier TEXTURE =
            Identifier.of(BossMod.MOD_ID, "textures/entity/cobblestone_spider.png");

    public CobblestoneSpiderRenderer(EntityRendererFactory.Context context) {
        super(
                context,
                new CobblestoneSpiderModel(context.getPart(CobblestoneSpiderModel.LAYER_LOCATION)),
                0.8F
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
