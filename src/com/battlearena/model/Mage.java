package com.battlearena.model;

import com.battlearena.capability.SpellCaster;
import com.battlearena.capability.StatusEffectable;
import com.battlearena.exception.InsufficientManaException;
import com.battlearena.exception.SkillOnCooldownException;

/**
 * Subclass penyihir yang mengimplementasikan SpellCaster dan StatusEffectable.
 */
public class Mage extends BattleCharacter implements StatusEffectable, SpellCaster {

    private final int maxMana;
    private int currentMana;
    private int spellPower;
    private String activeStatus;
    private int statusDuration;

    public Mage(String characterId, String name, int maxHp, int attackPower, int defense, int maxMana, int spellPower) {
        super(characterId, name, maxHp, attackPower, defense);
        this.maxMana = maxMana;
        this.currentMana = maxMana;
        this.spellPower = spellPower;
        this.activeStatus = "NONE";
        this.statusDuration = 0;
    }

    public int getSpellPower() {
        return spellPower;
    }

    public void setSpellPower(int spellPower) {
        // TODO: Validasi spellPower > 0 di Praktikum
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    @Override
    public int getCurrentMana() {
        return currentMana;
    }

    @Override
    public int getMaxMana() {
        return maxMana;
    }

    @Override
    public void restoreMana(int amount) {
        // TODO: Validasi amount > 0; pastikan currentMana tidak melebihi maxMana
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    @Override
    public void castSpell(String spellName, BattleCharacter target)
            throws InsufficientManaException, SkillOnCooldownException {
        // TODO: Validasi mana cukup dan cooldown == 0; lempar custom exception jika dilanggar
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    @Override
    public void performBasicAttack(BattleCharacter target) {
        // TODO: Implementasi serangan tongkat dasar dan regenerasi sedikit mana
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    @Override
    public void performSpecialSkill(BattleCharacter target) throws SkillOnCooldownException {
        // TODO: Implementasi Arcane Burst dengan cooldown khusus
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
