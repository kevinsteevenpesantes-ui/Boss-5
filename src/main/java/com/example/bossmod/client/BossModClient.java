package com.example.bossmod.client;

import com.example.bossmod.BossMod;
import com.example.bossmod.client.render.*;
import com.example.bossmod.entity.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;

public class BossModClient implements ClientModInitializer {

    public static final EntityModelLayer CONSUMED_SKELETON_LAYER =
            new EntityModelLayer(Identifier.of(BossMod.MOD_ID, "consumed_skeleton"), "main");

    public static final EntityModelLayer DARK_SKELETON_LAYER =
            new EntityModelLayer(Identifier.of(BossMod.MOD_ID, "dark_skeleton"), "main");

    public static final EntityModelLayer GHOST_SKELETON_LAYER =
            new EntityModelLayer(Identifier.of(BossMod.MOD_ID, "ghost_skeleton"), "main");

    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(SombraVorazModel.LAYER_LOCATION, SombraVorazModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(MiniBossOscuroModel.LAYER_LOCATION, MiniBossOscuroModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(CobblestoneSpiderModel.LAYER_LOCATION, CobblestoneSpiderModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(CONSUMED_SKELETON_LAYER, ConsumedDarkSkeletonModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(DARK_SKELETON_LAYER, ConsumedDarkSkeletonModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(GHOST_SKELETON_LAYER, GhostSkeletonModel::getTexturedModelData);

        EntityRendererRegistry.register(ModEntities.SOMBRA_VORAZ, SombraVorazRenderer::new);
        EntityRendererRegistry.register(ModEntities.SHADOW_BOLT, ShadowBoltRenderer::new);
        EntityRendererRegistry.register(ModEntities.CONSUMED_SKELETON, ctx ->
                new MinionSkeletonRenderer(ctx, CONSUMED_SKELETON_LAYER, Identifier.of(BossMod.MOD_ID, "textures/entity/esqueleto_consumido.png"), false));
        EntityRendererRegistry.register(ModEntities.DARK_SKELETON, ctx ->
                new MinionSkeletonRenderer(ctx, DARK_SKELETON_LAYER, Identifier.of(BossMod.MOD_ID, "textures/entity/esqueleto_oscuro.png"), false));
        EntityRendererRegistry.register(ModEntities.GHOST_SKELETON, ctx ->
                new MinionSkeletonRenderer(ctx, GHOST_SKELETON_LAYER, Identifier.of(BossMod.MOD_ID, "textures/entity/esqueleto_fantasma.png"), true));

        EntityRendererRegistry.register(ModEntities.COBBLESTONE_ZOMBIE, CobblestoneZombieRenderer::new);
        EntityRendererRegistry.register(ModEntities.CONSUMED_ZOMBIE, ConsumedZombieRenderer::new);
        EntityRendererRegistry.register(ModEntities.DARK_COBBLESTONE_ZOMBIE, DarkCobblestoneZombieRenderer::new);
        EntityRendererRegistry.register(ModEntities.COBBLESTONE_SPIDER, CobblestoneSpiderRenderer::new);
        EntityRendererRegistry.register(ModEntities.MINI_BOSS_OSCURO, MiniBossOscuroRenderer::new);
    }
}
