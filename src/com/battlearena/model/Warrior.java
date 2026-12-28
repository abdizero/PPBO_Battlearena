package com.battlearena.model;

import com.battlearena.exception.SkillOnCooldownException;

/**
 * Subclass prajurit jarak dekat dengan ketahanan armor (armorRating 0-100%).
 * Tidak mengimplementasikan SpellCaster agar bebas dari refused bequest.
 */
public class Warrior extends BattleCharacter {

    private int armorRating; // Rentang valid: 0 hingga 100 (%)

    public Warrior(String characterId, String name, int maxHp, int baseAttack, int armorRating) {
        super(characterId, name, maxHp, baseAttack);
        setArmorRating(armorRating);
    }

    public int getArmorRating() {
        return armorRating;
    }

    public void setArmorRating(int armorRating) {
        if (armorRating < 0 || armorRating > 100) {
            throw new IllegalArgumentException("armorRating wajib berada dalam rentang 0 hingga 100.");
        }
        this.armorRating = armorRating;
    }

    @Override
    public void takeDamage(int rawDamage) {
        if (rawDamage < 0) {
            throw new IllegalArgumentException("Damage tidak boleh bernilai negatif.");
        }
        if (rawDamage == 0) {
            return;
        }
        int mitigatedDamage = (int) Math.round(rawDamage * (100 - armorRating) / 100.0);
        if (mitigatedDamage < 1) {
            mitigatedDamage = 1;
        }
        super.takeDamage(mitigatedDamage);
    }

    @Override
    public void basicAttack(BattleCharacter target) {
        if (target == null || !target.isAlive()) {
            throw new IllegalStateException("Target tidak valid atau sudah gugur.");
        }
        target.takeDamage(getBaseAttack());
    }

    @Override
    public void specialSkill(BattleCharacter target) throws SkillOnCooldownException {
        if (target == null || !target.isAlive()) {
            throw new IllegalStateException("Target tidak valid atau sudah gugur.");
        }
        if (getCurrentCooldown() > 0) {
            throw new SkillOnCooldownException(
                    getName() + " tidak dapat menggunakan Shield Bash (sisa cooldown: "
                    + getCurrentCooldown() + " giliran).");
        }
        int skillDamage = (int) Math.round(getBaseAttack() * 1.5);
        target.takeDamage(skillDamage);
        target.applyStatusEffect("STUN", 1);
        setCooldown(2);
    }

    @Override
    public String getStatusSummary() {
        return super.getStatusSummary() + " | Armor: " + armorRating + "%";
    }
}
