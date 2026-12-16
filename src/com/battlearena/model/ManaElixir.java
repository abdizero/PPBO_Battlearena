package com.battlearena.model;

/**
 * Item pemulih Mana khusus untuk target yang mengimplementasikan SpellCaster.
 */
public class ManaElixir extends BattleItem {

    private final int manaRestoreAmount;

    public ManaElixir(String itemId, String itemName, int quantity, int manaRestoreAmount) {
        super(itemId, itemName, quantity);
        this.manaRestoreAmount = manaRestoreAmount;
    }

    public int getManaRestoreAmount() {
        return manaRestoreAmount;
    }

    @Override
    public void applyEffect(BattleCharacter target) {
        // TODO: Validasi target instanceof SpellCaster, panggil restoreMana(manaRestoreAmount), lalu consumeOne()
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }
}
