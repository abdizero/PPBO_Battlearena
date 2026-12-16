package com.battlearena.model;

import com.battlearena.capability.StatusEffectable;
import com.battlearena.exception.SkillOnCooldownException;

/**
 * Subclass pemanah jarak jauh berbasis critical rate.
 * Sengaja TIDAK mengimplementasikan SpellCaster.
 */
public class Archer extends BattleCharacter implements StatusEffectable {

    private double criticalRate; // Rentang valid: 0.0 - 1.0
    private int hiddenCritCounter; // Enkapsulasi ketat: state RNG internal tidak diekspos lewat getter
    private String activeStatus;
    private int statusDuration;

    public Archer(String characterId, String name, int maxHp, int attackPower, int defense, double criticalRate) {
        super(characterId, name, maxHp, attackPower, defense);
        this.criticalRate = criticalRate;
        this.hiddenCritCounter = 0;
        this.activeStatus = "NONE";
        this.statusDuration = 0;
    }

    public double getCriticalRate() {
        return criticalRate;
    }

    public void setCriticalRate(double criticalRate) {
        // TODO: Validasi rentang 0.0 - 1.0 di Praktikum
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    @Override
    public void performBasicAttack(BattleCharacter target) {
        // TODO: Implementasi panahan fisik dengan peluang critical hit (update hiddenCritCounter)
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    @Override
    public void performSpecialSkill(BattleCharacter target) throws SkillOnCooldownException {
        // TODO: Implementasi Piercing Arrow; lempar SkillOnCooldownException jika cooldown > 0
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    @Override
    public String getStatusSummary() {
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    @Override
    public void applyStatus(String statusName, int durationTurns) {
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    @Override
    public void processTurnEffect() {
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    @Override
    public void clearStatus() {
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    @Override
    public String getActiveStatus() {
        return activeStatus;
    }
}
