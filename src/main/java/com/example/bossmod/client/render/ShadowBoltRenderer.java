package com.example.bossmod.client.render;

import com.example.bossmod.entity.ShadowBoltEntity;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.state.EntityRenderState;

public class ShadowBoltRenderer extends EntityRenderer<ShadowBoltEntity, EntityRenderState> {

    public ShadowBoltRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }

    @Override
    public boolean shouldRender(ShadowBoltEntity entity, Frustum frustum, double x, double y, double z) {
        return true;
    }
}
