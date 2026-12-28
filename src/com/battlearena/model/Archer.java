package com.battlearena.model;

import com.battlearena.exception.SkillOnCooldownException;
import java.util.Random;

/**
 * Subclass pemanah jarak jauh dengan mekanisme peluang serangan kritis (criticalChance).
 * Tidak mengimplementasikan SpellCaster agar bebas dari refused bequest.
 */
public class Archer extends BattleCharacter {

    private double criticalChance; // Rentang valid: 0.0 hingga 1.0
    private final Random random;
    private boolean lastAttackCritical;

    public Archer(String characterId, String name, int maxHp, int baseAttack, double criticalChance) {
        super(characterId, name, maxHp, baseAttack);
        setCriticalChance(criticalChance);
        this.random = new Random();
        this.lastAttackCritical = false;
    }

    public double getCriticalChance() {
        return criticalChance;
    }

    public void setCriticalChance(double criticalChance) {
        if (criticalChance < 0.0 || criticalChance > 1.0) {
            throw new IllegalArgumentException("criticalChance wajib berada pada rentang 0.0 hingga 1.0.");
        }
        this.criticalChance = criticalChance;
    }

    public boolean wasLastAttackCritical() {
        return lastAttackCritical;
    }

    @Override
    public void basicAttack(BattleCharacter target) {
        if (target == null || !target.isAlive()) {
            throw new IllegalStateException("Target tidak valid atau sudah gugur.");
        }
        lastAttackCritical = random.nextDouble() < criticalChance;
        int damage = lastAttackCritical ? getBaseAttack() * 2 : getBaseAttack();
        target.takeDamage(damage);
    }

    @Override
    public void specialSkill(BattleCharacter target) throws SkillOnCooldownException {
        if (target == null || !target.isAlive()) {
            throw new IllegalStateException("Target tidak valid atau sudah gugur.");
        }
        if (getCurrentCooldown() > 0) {
            throw new SkillOnCooldownException(
                    getName() + " tidak dapat menggunakan Poison Arrow (sisa cooldown: "
                    + getCurrentCooldown() + " giliran).");
        }
        lastAttackCritical = random.nextDouble() < criticalChance;
        double multiplier = lastAttackCritical ? 2.2 : 1.6;
        int skillDamage = (int) Math.round(getBaseAttack() * multiplier);
        target.takeDamage(skillDamage);
        target.applyStatusEffect("POISON", 2);
        setCooldown(2);
    }

    @Override
    public String getStatusSummary() {
        return super.getStatusSummary() + String.format(" | Crit: %.0f%%", criticalChance * 100);
    }
}
