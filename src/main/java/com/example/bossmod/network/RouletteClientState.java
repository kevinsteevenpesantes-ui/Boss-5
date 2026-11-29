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

    private RouletteClientState() {
    }

    public static void startSpin(int targetSegmentIndex, long seed) {
        int clamped = Math.floorMod(targetSegmentIndex, ModRouletteNetworking.SEGMENT_COUNT);
        float sliceAngle = 360.0F / ModRouletteNetworking.SEGMENT_COUNT;
        // Centro del segmento objetivo medido en sentido horario desde arriba (0 deg)
        float desiredRestAngle = (clamped * sliceAngle + sliceAngle * 0.5F) % 360.0F;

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

    public static void update(float deltaSeconds) {
        if (spinning) {
            double elapsed = nowSeconds() - spinStartTimeSec;
            double progress = Math.min(1.0, Math.max(0.0, elapsed / spinDurationSec));
            // Curva ease-out cubica suave para frenado realista
            double eased = 1.0 - Math.pow(1.0 - progress, 3.0);
            currentAngleDeg = (float) (startAngleDeg + (targetAngleDeg - startAngleDeg) * eased);

            if (progress >= 1.0) {
                currentAngleDeg = targetAngleDeg;
                spinning = false;
                hideTimerSec = 2.6F;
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
