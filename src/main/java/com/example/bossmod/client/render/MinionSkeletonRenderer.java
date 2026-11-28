package com.example.bossmod.client.render;

import com.example.bossmod.entity.ModMinionSkeletonEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class MinionSkeletonRenderer<M extends EntityModel<LivingEntityRenderState>>
        extends MobEntityRenderer<ModMinionSkeletonEntity, LivingEntityRenderState, M> {

    private final Identifier texture;
    private final boolean ghost;

    @SuppressWarnings("unchecked")
    public MinionSkeletonRenderer(EntityRendererFactory.Context context, EntityModelLayer layer, Identifier texture, boolean ghost) {
        super(context, (M) (ghost ? new GhostSkeletonModel(context.getPart(layer)) : new ConsumedDarkSkeletonModel(context.getPart(layer))), 0.5f);
        this.texture = texture;
        this.ghost = ghost;
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    protected void scale(LivingEntityRenderState state, MatrixStack matrices) {
        if (ghost) {
            float bob = (float) Math.sin(state.age * 0.15f) * 0.08f;
            matrices.translate(0.0f, -0.15f + bob, 0.0f);
        }
    }

    @Override
    public Identifier getTexture(LivingEntityRenderState state) {
        return texture;
    }
}
