package com.battlearena.model;

/**
 * Abstract superclass untuk seluruh item pertarungan (Hierarki Inheritance 2).
 */
public abstract class BattleItem {

    private final String itemId;
    private final String itemName;
    private int quantity;

    public BattleItem(String itemId, String itemName, int quantity) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.quantity = quantity;
    }

    public String getItemId() {
        return itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public int getQuantity() {
        return quantity;
    }

    protected void consumeOne() {
        // TODO: Validasi quantity > 0 sebelum mengurangi stok sebesar 1
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    public void addQuantity(int amount) {
        // TODO: Validasi amount > 0 sebelum menambah stok
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    // Method abstrak yang wajib di-override oleh setiap jenis item
    public abstract void applyEffect(BattleCharacter target);
}
