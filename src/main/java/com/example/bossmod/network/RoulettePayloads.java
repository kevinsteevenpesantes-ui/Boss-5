package com.example.bossmod.network;

import com.example.bossmod.BossMod;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public final class RoulettePayloads {

    private RoulettePayloads() {
    }

    public record SpinRequestPayload(int targetSegmentIndex) implements CustomPayload {
        public static final Id<SpinRequestPayload> ID =
                new Id<>(Identifier.of(BossMod.MOD_ID, "roulette_spin_request"));

        public static final PacketCodec<PacketByteBuf, SpinRequestPayload> CODEC =
                PacketCodec.tuple(
                        PacketCodecs.VAR_INT, SpinRequestPayload::targetSegmentIndex,
                        SpinRequestPayload::new
                );

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record SpinStartPayload(int targetSegmentIndex, long seed) implements CustomPayload {
        public static final Id<SpinStartPayload> ID =
                new Id<>(Identifier.of(BossMod.MOD_ID, "roulette_spin_start"));

        public static final PacketCodec<PacketByteBuf, SpinStartPayload> CODEC =
                PacketCodec.tuple(
                        PacketCodecs.VAR_INT, SpinStartPayload::targetSegmentIndex,
                        PacketCodecs.LONG, SpinStartPayload::seed,
                        SpinStartPayload::new
                );

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record AnnouncementPayload(String message) implements CustomPayload {
        public static final Id<AnnouncementPayload> ID =
                new Id<>(Identifier.of(BossMod.MOD_ID, "roulette_announcement"));

        public static final PacketCodec<PacketByteBuf, AnnouncementPayload> CODEC =
                PacketCodec.tuple(
                        PacketCodecs.STRING, AnnouncementPayload::message,
                        AnnouncementPayload::new
                );

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record NightDurationPayload(float seconds) implements CustomPayload {
        public static final Id<NightDurationPayload> ID =
                new Id<>(Identifier.of(BossMod.MOD_ID, "roulette_night_duration"));

        public static final PacketCodec<PacketByteBuf, NightDurationPayload> CODEC =
                PacketCodec.tuple(
                        PacketCodecs.FLOAT, NightDurationPayload::seconds,
                        NightDurationPayload::new
                );

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record NightRiftStartPayload(float durationSeconds) implements CustomPayload {
        public static final Id<NightRiftStartPayload> ID =
                new Id<>(Identifier.of(BossMod.MOD_ID, "roulette_night_rift_start"));

        public static final PacketCodec<PacketByteBuf, NightRiftStartPayload> CODEC =
                PacketCodec.tuple(
                        PacketCodecs.FLOAT, NightRiftStartPayload::durationSeconds,
                        NightRiftStartPayload::new
                );

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record QuickTimePayload(long timeOfDay) implements CustomPayload {
        public static final Id<QuickTimePayload> ID =
                new Id<>(Identifier.of(BossMod.MOD_ID, "roulette_quick_time"));

        public static final PacketCodec<PacketByteBuf, QuickTimePayload> CODEC =
                PacketCodec.tuple(
                        PacketCodecs.LONG, QuickTimePayload::timeOfDay,
                        QuickTimePayload::new
                );

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }
}
