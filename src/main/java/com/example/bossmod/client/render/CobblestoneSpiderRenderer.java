package com.example.bossmod.client.render;

import com.example.bossmod.BossMod;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.SpiderEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.util.Identifier;

public class CobblestoneSpiderRenderer extends SpiderEntityRenderer {
    private static final Identifier TEXTURE =
            Identifier.of(BossMod.MOD_ID, "textures/entity/cobblestone_spider.png");

    public CobblestoneSpiderRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public Identifier getTexture(LivingEntityRenderState state) {
        return TEXTURE;
    }
}
