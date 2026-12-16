package com.battlearena.model;

import com.battlearena.capability.StatusEffectable;
import com.battlearena.exception.SkillOnCooldownException;

/**
 * Subclass petarung fisik jarak dekat dengan mekanik armor bonus.
 * Sengaja TIDAK mengimplementasikan SpellCaster agar bebas dari pewarisan paksaan.
 */
public class Warrior extends BattleCharacter implements StatusEffectable {

    private int armorBonus;
    private boolean shieldGuardActive;
    private String activeStatus;
    private int statusDuration;

    public Warrior(String characterId, String name, int maxHp, int attackPower, int defense, int armorBonus) {
        super(characterId, name, maxHp, attackPower, defense);
        this.armorBonus = armorBonus;
        this.shieldGuardActive = false;
        this.activeStatus = "NONE";
        this.statusDuration = 0;
    }

    public int getArmorBonus() {
        return armorBonus;
    }

    public void setArmorBonus(int armorBonus) {
        // TODO: Validasi armorBonus >= 0 di Praktikum
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    public boolean isShieldGuardActive() {
        return shieldGuardActive;
    }

    public void activateShieldGuard() {
        // TODO: Aktifkan mode bertahan sementara untuk mengurangi damage masuk
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    @Override
    public void performBasicAttack(BattleCharacter target) {
        // TODO: Implementasi serangan pedang fisik ke target
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    @Override
    public void performSpecialSkill(BattleCharacter target) throws SkillOnCooldownException {
        // TODO: Implementasi Shield Bash; lempar SkillOnCooldownException jika cooldown > 0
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
