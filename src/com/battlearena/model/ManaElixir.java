package com.battlearena.model;

import com.battlearena.capability.SpellCaster;

/**
 * Item habis pakai untuk memulihkan Mana khusus karakter bertipe SpellCaster.
 */
public class ManaElixir extends BattleItem {

    private final int manaRestoreAmount;

    public ManaElixir(String itemId, String itemName, int manaRestoreAmount) {
        super(itemId, itemName);
        if (manaRestoreAmount <= 0) {
            throw new IllegalArgumentException("manaRestoreAmount wajib bernilai > 0.");
        }
        this.manaRestoreAmount = manaRestoreAmount;
    }

    public int getManaRestoreAmount() {
        return manaRestoreAmount;
    }

    @Override
    public void applyEffect(BattleCharacter target) {
        if (target == null) {
            throw new IllegalArgumentException("Target item tidak boleh null.");
        }
        if (!target.isAlive()) {
            throw new IllegalStateException("ManaElixir tidak dapat digunakan pada karakter yang sudah gugur.");
        }
        if (!(target instanceof SpellCaster)) {
            throw new IllegalStateException(
                    "ManaElixir ditolak: " + target.getName() + " bukan SpellCaster.");
        }
        ((SpellCaster) target).restoreMana(manaRestoreAmount);
    }
}
