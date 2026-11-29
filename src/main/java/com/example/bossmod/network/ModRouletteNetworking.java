package com.example.bossmod.network;

import com.example.bossmod.BossMod;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

import java.util.concurrent.ThreadLocalRandom;

public final class ModRouletteNetworking {

    public static final int SEGMENT_COUNT = 8;
    public static final int BLACK_INDEX = 0;

    private static final String[] COLOR_NAMES = {
            "Negro",
            "Celeste",
            "Naranja",
            "Verde",
            "Azul",
            "Amarillo",
            "Morado",
            "Rosa"
    };

    private ModRouletteNetworking() {
    }

    public static String getColorName(int index) {
        if (index < 0 || index >= COLOR_NAMES.length) {
            return "Desconocido";
        }
        return COLOR_NAMES[index];
    }

    public static void registerCommonPayloads() {
        PayloadTypeRegistry.playC2S().register(
                RoulettePayloads.SpinRequestPayload.ID,
                RoulettePayloads.SpinRequestPayload.CODEC
        );
        PayloadTypeRegistry.playS2C().register(
                RoulettePayloads.SpinStartPayload.ID,
                RoulettePayloads.SpinStartPayload.CODEC
        );
        PayloadTypeRegistry.playC2S().register(
                RoulettePayloads.AnnouncementPayload.ID,
                RoulettePayloads.AnnouncementPayload.CODEC
        );
        PayloadTypeRegistry.playS2C().register(
                RoulettePayloads.AnnouncementPayload.ID,
                RoulettePayloads.AnnouncementPayload.CODEC
        );
    }

    public static void registerServerReceivers() {
        ServerPlayNetworking.registerGlobalReceiver(
                RoulettePayloads.SpinRequestPayload.ID,
                (payload, context) -> {
                    ServerPlayerEntity sender = context.player();
                    MinecraftServer server = context.server();
                    server.execute(() -> {
                        int chosenIndex = payload.targetSegmentIndex();
                        if (chosenIndex < 0 || chosenIndex >= SEGMENT_COUNT) {
                            chosenIndex = ThreadLocalRandom.current().nextInt(SEGMENT_COUNT);
                        }

                        long seed = ThreadLocalRandom.current().nextLong();
                        RoulettePayloads.SpinStartPayload startPayload =
                                new RoulettePayloads.SpinStartPayload(chosenIndex, seed);

                        for (ServerPlayerEntity player : PlayerLookup.all(server)) {
                            ServerPlayNetworking.send(player, startPayload);
                        }

                        if (chosenIndex == BLACK_INDEX) {
                            ServerWorld world = sender.getServerWorld();
                            world.setTimeOfDay(18000L);

                            String nightMsg = "La ruleta saco NEGRO: ha caido la noche.";
                            RoulettePayloads.AnnouncementPayload nightPayload =
                                    new RoulettePayloads.AnnouncementPayload(nightMsg);
                            for (ServerPlayerEntity player : PlayerLookup.all(server)) {
                                ServerPlayNetworking.send(player, nightPayload);
                            }
                        } else {
                            BossMod.LOGGER.info("Ruleta lanzada -> {} (indice {})",
                                    getColorName(chosenIndex), chosenIndex);
                        }
                    });
                }
        );

        ServerPlayNetworking.registerGlobalReceiver(
                RoulettePayloads.AnnouncementPayload.ID,
                (payload, context) -> {
                    MinecraftServer server = context.server();
                    String cleanMessage = payload.message().trim();
                    if (cleanMessage.isEmpty()) {
                        return;
                    }
                    if (cleanMessage.length() > 140) {
                        cleanMessage = cleanMessage.substring(0, 140);
                    }
                    final String finalMsg = cleanMessage;
                    server.execute(() -> {
                        RoulettePayloads.AnnouncementPayload broadcast =
                                new RoulettePayloads.AnnouncementPayload(finalMsg);
                        for (ServerPlayerEntity player : PlayerLookup.all(server)) {
                            ServerPlayNetworking.send(player, broadcast);
                        }
                        server.sendMessage(Text.literal("[Aviso Ruleta] " + finalMsg));
                    });
                }
        );
    }
}
