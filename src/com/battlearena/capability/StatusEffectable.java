package com.battlearena.capability;

/**
 * Kontrak perilaku (can-do) untuk entitas yang dapat menerima,
 * memproses, dan menghapus efek status per giliran (misal: BURN, POISON, STUN).
 */
public interface StatusEffectable {

    void applyStatus(String statusName, int durationTurns);

    void processTurnEffect();

    void clearStatus();

    String getActiveStatus();
}
