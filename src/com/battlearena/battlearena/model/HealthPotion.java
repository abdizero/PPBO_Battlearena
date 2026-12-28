package com.battlearena.model;

/**
 * Item habis pakai untuk memulihkan HP seluruh turunan BattleCharacter.
 */
public class HealthPotion extends BattleItem {

    private final int healAmount;

    public HealthPotion(String itemId, String itemName, int healAmount) {
        super(itemId, itemName);
        if (healAmount <= 0) {
            throw new IllegalArgumentException("healAmount wajib bernilai > 0.");
        }
        this.healAmount = healAmount;
    }

    public int getHealAmount() {
        return healAmount;
    }

    @Override
    public void applyEffect(BattleCharacter target) {
        if (target == null) {
            throw new IllegalArgumentException("Target item tidak boleh null.");
        }
        if (!target.isAlive()) {
            throw new IllegalStateException("HealthPotion tidak dapat digunakan pada karakter yang sudah gugur.");
        }
        target.heal(healAmount);
    }
}
