package com.battlearena.model;

import com.battlearena.capability.SpellCaster;
import com.battlearena.exception.InsufficientManaException;
import com.battlearena.exception.SkillOnCooldownException;

/**
 * Subclass penyihir yang memiliki sistem mana dan mengimplementasikan SpellCaster.
 */
public class Mage extends BattleCharacter implements SpellCaster {

    public static final int SPELL_MANA_COST = 30;

    private int maxMana;
    private int currentMana;

    public Mage(String characterId, String name, int maxHp, int baseAttack, int maxMana) {
        super(characterId, name, maxHp, baseAttack);
        if (maxMana <= 0) {
            throw new IllegalArgumentException("maxMana wajib bernilai > 0.");
        }
        this.maxMana = maxMana;
        this.currentMana = maxMana;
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
        if (amount <= 0) {
            throw new IllegalArgumentException("Jumlah pemulihan mana wajib > 0.");
        }
        this.currentMana = Math.min(this.maxMana, this.currentMana + amount);
    }

    @Override
    public void castSpell(BattleCharacter target)
            throws InsufficientManaException, SkillOnCooldownException {
        if (target == null || !target.isAlive()) {
            throw new IllegalStateException("Target tidak valid atau sudah gugur.");
        }
        if (getCurrentCooldown() > 0) {
            throw new SkillOnCooldownException(
                    getName() + " tidak dapat merapal mantra (sisa cooldown: "
                    + getCurrentCooldown() + " giliran).");
        }
        if (currentMana < SPELL_MANA_COST) {
            throw new InsufficientManaException(
                    getName() + " kekurangan mana! Dibutuhkan " + SPELL_MANA_COST
                    + " MP, tersedia " + currentMana + " MP.");
        }

        currentMana -= SPELL_MANA_COST;
        int magicDamage = (int) Math.round(getBaseAttack() * 1.8);
        target.takeDamage(magicDamage);
        target.applyStatusEffect("BURN", 2);
        setCooldown(2);
    }

    @Override
    public void basicAttack(BattleCharacter target) {
        if (target == null || !target.isAlive()) {
            throw new IllegalStateException("Target tidak valid atau sudah gugur.");
        }
        target.takeDamage(getBaseAttack());
        restoreMana(10);
    }

    @Override
    public void specialSkill(BattleCharacter target) throws SkillOnCooldownException {
        if (target == null || !target.isAlive()) {
            throw new IllegalStateException("Target tidak valid atau sudah gugur.");
        }
        if (getCurrentCooldown() > 0) {
            throw new SkillOnCooldownException(
                    getName() + " tidak dapat menggunakan Arcane Surge (sisa cooldown: "
                    + getCurrentCooldown() + " giliran).");
        }
        int arcaneDamage = (int) Math.round(getBaseAttack() * 1.4);
        target.takeDamage(arcaneDamage);
        setCooldown(2);
    }

    @Override
    public String getStatusSummary() {
        return super.getStatusSummary() + String.format(" | MP: %d/%d", currentMana, maxMana);
    }
}
