package com.battlearena.capability;

/**
 * Kontrak perilaku (can-do) untuk entitas yang dapat menerima dan memproses
 * efek status berkala per giliran (misal: BURN, POISON, STUN).
 */
public interface StatusEffectable {

    void applyStatusEffect(String effectType, int durationTurns);

    void tickStatusEffects();

    boolean hasActiveEffect(String effectType);
}
