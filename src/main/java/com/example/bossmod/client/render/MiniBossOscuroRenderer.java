package com.example.bossmod.client.render;

import com.example.bossmod.BossMod;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.WardenEntityRenderer;
import net.minecraft.client.render.entity.state.WardenEntityRenderState;
import net.minecraft.util.Identifier;

public class MiniBossOscuroRenderer extends WardenEntityRenderer {
    private static final Identifier TEXTURE =
            Identifier.of(BossMod.MOD_ID, "textures/entity/mini_boss_oscuro.png");

    public MiniBossOscuroRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public Identifier getTexture(WardenEntityRenderState state) {
        return TEXTURE;
    }
}
