package com.example.bossmod.network;

import com.example.bossmod.BossMod;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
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

    private static float nightTransitionSeconds = 6.0F;
    private static boolean nightTransitionActive = false;
    private static ServerWorld transitionWorld = null;
    private static long startTimeOfDay = 0L;
    private static long targetTimeOfDay = 18000L;
    private static int elapsedTicks = 0;
    private static int totalTicks = 120;

    private ModRouletteNetworking() {
    }

    public static String getColorName(int index) {
        if (index < 0 || index >= COLOR_NAMES.length) {
            return "Desconocido";
        }
        return COLOR_NAMES[index];
    }

    public static float getNightTransitionSeconds() {
        return nightTransitionSeconds;
    }

    public static void setNightTransitionSeconds(float seconds) {
        if (Float.isNaN(seconds) || Float.isInfinite(seconds)) {
            return;
        }
        nightTransitionSeconds = Math.max(0.5F, Math.min(120.0F, seconds));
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
        PayloadTypeRegistry.playC2S().register(
                RoulettePayloads.NightDurationPayload.ID,
                RoulettePayloads.NightDurationPayload.CODEC
        );
        PayloadTypeRegistry.playS2C().register(
                RoulettePayloads.NightRiftStartPayload.ID,
                RoulettePayloads.NightRiftStartPayload.CODEC
        );
        PayloadTypeRegistry.playC2S().register(
                RoulettePayloads.QuickTimePayload.ID,
                RoulettePayloads.QuickTimePayload.CODEC
        );
    }

    public static void registerServerReceivers() {
        ServerTickEvents.END_SERVER_TICK.register(ModRouletteNetworking::onServerTick);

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
                            startGradualNightTransition(world);

                            RoulettePayloads.NightRiftStartPayload riftPayload =
                                    new RoulettePayloads.NightRiftStartPayload(nightTransitionSeconds);
                            for (ServerPlayerEntity player : PlayerLookup.all(server)) {
                                ServerPlayNetworking.send(player, riftPayload);
                            }

                            String nightMsg = String.format(
                                    "La ruleta saco NEGRO: rasgando el cielo en %.1f s.",
                                    nightTransitionSeconds
                            );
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

        ServerPlayNetworking.registerGlobalReceiver(
                RoulettePayloads.NightDurationPayload.ID,
                (payload, context) -> {
                    MinecraftServer server = context.server();
                    float sec = payload.seconds();
                    server.execute(() -> {
                        setNightTransitionSeconds(sec);
                        BossMod.LOGGER.info("Duracion de transicion a noche configurada a {} s",
                                nightTransitionSeconds);
                    });
                }
        );

        ServerPlayNetworking.registerGlobalReceiver(
                RoulettePayloads.QuickTimePayload.ID,
                (payload, context) -> {
                    ServerPlayerEntity sender = context.player();
                    MinecraftServer server = context.server();
                    long desiredTime = payload.timeOfDay();
                    server.execute(() -> {
                        nightTransitionActive = false;
                        transitionWorld = null;
                        ServerWorld world = sender.getServerWorld();
                        world.setTimeOfDay(desiredTime);
                    });
                }
        );
    }

    private static void startGradualNightTransition(ServerWorld world) {
        long currentDayTime = world.getTimeOfDay() % 24000L;
        long desiredNight = 18000L;
        long delta = (desiredNight - currentDayTime + 24000L) % 24000L;
        if (delta == 0L) {
            delta = 24000L;
        }

        transitionWorld = world;
        startTimeOfDay = world.getTimeOfDay();
        targetTimeOfDay = startTimeOfDay + delta;
        elapsedTicks = 0;
        totalTicks = Math.max(10, Math.round(nightTransitionSeconds * 20.0F));
        nightTransitionActive = true;
    }

    private static void onServerTick(MinecraftServer server) {
        if (!nightTransitionActive || transitionWorld == null) {
            return;
        }

        elapsedTicks++;
        double progress = Math.min(1.0, (double) elapsedTicks / (double) totalTicks);
        double eased = progress * progress * (3.0 - 2.0 * progress);
        long nextTime = startTimeOfDay + Math.round((targetTimeOfDay - startTimeOfDay) * eased);

        transitionWorld.setTimeOfDay(nextTime);

        if (elapsedTicks >= totalTicks) {
            transitionWorld.setTimeOfDay(targetTimeOfDay);
            nightTransitionActive = false;
            transitionWorld = null;
        }
    }
}
