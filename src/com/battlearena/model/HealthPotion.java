package com.battlearena.model;

/**
 * Item pemulih HP untuk semua turunan BattleCharacter.
 */
public class HealthPotion extends BattleItem {

    private final int healAmount;

    public HealthPotion(String itemId, String itemName, int quantity, int healAmount) {
        super(itemId, itemName, quantity);
        this.healAmount = healAmount;
    }

    public int getHealAmount() {
        return healAmount;
    }

    @Override
    public void applyEffect(BattleCharacter target) {
        // TODO: Validasi stok > 0 dan target hidup, panggil target.heal(healAmount) dan consumeOne()
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }
}
