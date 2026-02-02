package com.finalexam.aurawell.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class WellnessTimerManager {

    private static final String PREFS = "AuraWellTimerPrefs";
    private static final String KEY_PHASE = "phase"; // IDLE, FOCUS, BREAK
    private static final String KEY_PHASE_END_AT = "phaseEndAt";

    public enum Phase {
        IDLE,
        FOCUS,
        BREAK
    }

    private final SharedPreferences prefs;

    public WellnessTimerManager(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void startFocus(long durationMillis) {
        long endAt = System.currentTimeMillis() + durationMillis;
        saveState(Phase.FOCUS, endAt);
    }

    public void startBreak(long durationMillis) {
        long endAt = System.currentTimeMillis() + durationMillis;
        saveState(Phase.BREAK, endAt);
    }

    public void clear() {
        saveState(Phase.IDLE, 0);
    }

    public Phase getPhase() {
        String value = prefs.getString(KEY_PHASE, Phase.IDLE.name());
        try {
            return Phase.valueOf(value);
        } catch (IllegalArgumentException e) {
            return Phase.IDLE;
        }
    }

    public long getPhaseEndAt() {
        return prefs.getLong(KEY_PHASE_END_AT, 0);
    }

    public boolean isOnBreak() {
        return getPhase() == Phase.BREAK && getMillisRemaining() > 0;
    }

    public long getMillisRemaining() {
        long endAt = getPhaseEndAt();
        if (endAt <= 0) return 0;
        long diff = endAt - System.currentTimeMillis();
        return Math.max(diff, 0);
    }

    private void saveState(Phase phase, long endAt) {
        prefs.edit()
                .putString(KEY_PHASE, phase.name())
                .putLong(KEY_PHASE_END_AT, endAt)
                .apply();
    }
}


