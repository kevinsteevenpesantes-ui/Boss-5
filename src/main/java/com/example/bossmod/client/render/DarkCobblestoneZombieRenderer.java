package com.example.bossmod.client.render;

import com.example.bossmod.BossMod;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.ZombieEntityRenderer;
import net.minecraft.client.render.entity.state.ZombieEntityRenderState;
import net.minecraft.util.Identifier;

public class DarkCobblestoneZombieRenderer extends ZombieEntityRenderer {
    private static final Identifier TEXTURE =
            Identifier.of(BossMod.MOD_ID, "textures/entity/dark_cobblestone_zombie.png");

    public DarkCobblestoneZombieRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public Identifier getTexture(ZombieEntityRenderState state) {
        return TEXTURE;
    }
}
