package com.battlearena.model;

/**
 * Abstract superclass untuk seluruh item pertarungan habis pakai (Hierarki Inheritance 2).
 */
public abstract class BattleItem {

    private final String itemId;
    private final String itemName;

    public BattleItem(String itemId, String itemName) {
        if (itemId == null || itemId.trim().isEmpty()) {
            throw new IllegalArgumentException("itemId tidak boleh kosong.");
        }
        if (itemName == null || itemName.trim().isEmpty()) {
            throw new IllegalArgumentException("itemName tidak boleh kosong.");
        }
        this.itemId = itemId.trim();
        this.itemName = itemName.trim();
    }

    public String getItemId() {
        return itemId;
    }

    public String getItemName() {
        return itemName;
    }

    /**
     * Menerapkan efek item secara polimorfik pada karakter target.
     *
     * @param target karakter penerima efek item
     */
    public abstract void applyEffect(BattleCharacter target);

    @Override
    public String toString() {
        return itemName + " (" + itemId + ")";
    }
}
