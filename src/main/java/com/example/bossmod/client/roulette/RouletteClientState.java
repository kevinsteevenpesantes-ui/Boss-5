package com.example.bossmod.client.roulette;

import com.example.bossmod.network.ModRouletteNetworking;

public final class RouletteClientState {

    private static boolean spinning = false;
    private static boolean visible = false;
    private static float currentAngleDeg = 0.0F;
    private static float startAngleDeg = 0.0F;
    private static float targetAngleDeg = 0.0F;
    private static double spinStartTimeSec = 0.0;
    private static double spinDurationSec = 4.2;
    private static int resultIndex = -1;
    private static float hideTimerSec = 0.0F;

    private static String announcementText = "";
    private static boolean announcementHiddenByUser = false;

    private static boolean nightRiftActive = false;
    private static boolean riftEnabled = true;
    private static double nightRiftStartSec = 0.0;
    private static double nightRiftDurationSec = 6.0;

    private RouletteClientState() {
    }

    public static void startSpin(int targetSegmentIndex, long seed) {
        int clamped = Math.floorMod(targetSegmentIndex, ModRouletteNetworking.SEGMENT_COUNT);
        float sliceAngle = 360.0F / ModRouletteNetworking.SEGMENT_COUNT;
        float sliceCenterDeg = clamped * sliceAngle + sliceAngle * 0.5F;
        float desiredRestAngle = (360.0F - (sliceCenterDeg % 360.0F)) % 360.0F;

        float normalizedCurrent = ((currentAngleDeg % 360.0F) + 360.0F) % 360.0F;
        float deltaToTarget = (desiredRestAngle - normalizedCurrent + 360.0F) % 360.0F;
        int extraTurns = 5 + (int) (Math.abs(seed) % 3);

        startAngleDeg = currentAngleDeg;
        targetAngleDeg = currentAngleDeg + extraTurns * 360.0F + deltaToTarget;
        spinStartTimeSec = nowSeconds();
        spinDurationSec = 4.2;
        resultIndex = clamped;
        hideTimerSec = 0.0F;
        spinning = true;
        visible = true;
    }

    public static void startNightRift(float durationSeconds) {
        nightRiftDurationSec = Math.max(0.5, Math.min(120.0, durationSeconds));
        nightRiftStartSec = nowSeconds();
        nightRiftActive = true;
    }

    public static void toggleRiftEnabled() {
        riftEnabled = !riftEnabled;
    }

    public static boolean isRiftEnabled() {
        return riftEnabled;
    }

    public static boolean isNightRiftActive() {
        return nightRiftActive && riftEnabled;
    }

    public static float getNightRiftProgress() {
        if (!nightRiftActive) {
            return 0.0F;
        }
        double elapsed = nowSeconds() - nightRiftStartSec;
        return (float) Math.min(1.0, Math.max(0.0, elapsed / nightRiftDurationSec));
    }

    public static void update(float deltaSeconds) {
        if (nightRiftActive) {
            double elapsed = nowSeconds() - nightRiftStartSec;
            if (elapsed >= nightRiftDurationSec + 0.8) {
                nightRiftActive = false;
            }
        }

        if (spinning) {
            double elapsed = nowSeconds() - spinStartTimeSec;
            double progress = Math.min(1.0, Math.max(0.0, elapsed / spinDurationSec));
            double eased = 1.0 - Math.pow(1.0 - progress, 3.0);
            currentAngleDeg = (float) (startAngleDeg + (targetAngleDeg - startAngleDeg) * eased);

            if (progress >= 1.0) {
                currentAngleDeg = targetAngleDeg;
                spinning = false;
                hideTimerSec = 2.8F;
            }
        } else if (visible && hideTimerSec > 0.0F) {
            hideTimerSec -= deltaSeconds;
            if (hideTimerSec <= 0.0F) {
                visible = false;
            }
        }
    }

    public static void setAnnouncement(String message) {
        announcementText = message == null ? "" : message;
        announcementHiddenByUser = false;
    }

    public static void toggleAnnouncementVisibility() {
        if (!announcementText.isEmpty()) {
            announcementHiddenByUser = !announcementHiddenByUser;
        }
    }

    public static boolean isVisible() {
        return visible;
    }

    public static boolean isSpinning() {
        return spinning;
    }

    public static float getCurrentAngleDeg() {
        return currentAngleDeg;
    }

    public static int getResultIndex() {
        return resultIndex;
    }

    public static String getAnnouncementText() {
        return announcementText;
    }

    public static boolean isAnnouncementHiddenByUser() {
        return announcementHiddenByUser;
    }

    private static double nowSeconds() {
        return System.nanoTime() / 1_000_000_000.0;
    }
}
