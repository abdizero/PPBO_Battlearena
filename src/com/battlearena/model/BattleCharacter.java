package com.battlearena.model;

import com.battlearena.exception.SkillOnCooldownException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Abstract superclass untuk seluruh entitas petarung di dalam arena (Hierarki Inheritance 1).
 * Menerapkan enkapsulasi ketat: currentHp tidak memiliki setter langsung.
 */
public abstract class BattleCharacter {

    private final String characterId;
    private String name;
    private final int maxHp;
    protected int currentHp;
    private int attackPower;
    private int defense;
    protected int skillCooldownRemaining;
    private final List<BattleItem> inventory;

    public BattleCharacter(String characterId, String name, int maxHp, int attackPower, int defense) {
        this.characterId = characterId;
        this.name = name;
        this.maxHp = maxHp;
        this.currentHp = maxHp;
        this.attackPower = attackPower;
        this.defense = defense;
        this.skillCooldownRemaining = 0;
        this.inventory = new ArrayList<>();
    }

    public String getCharacterId() {
        return characterId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        // TODO: Validasi nama tidak boleh null atau kosong di Praktikum
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getCurrentHp() {
        return currentHp;
    }

    public int getAttackPower() {
        return attackPower;
    }

    public void setAttackPower(int attackPower) {
        // TODO: Validasi attackPower harus > 0 di Praktikum
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    public int getDefense() {
        return defense;
    }

    public void setDefense(int defense) {
        // TODO: Validasi defense tidak boleh negatif di Praktikum
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    public int getSkillCooldownRemaining() {
        return skillCooldownRemaining;
    }

    public boolean isAlive() {
        return currentHp > 0;
    }

    public List<BattleItem> getInventory() {
        return Collections.unmodifiableList(inventory);
    }

    public void addItem(BattleItem item) {
        // TODO: Validasi item tidak null lalu tambahkan ke inventory di Praktikum
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    public void takeDamage(int rawDamage) {
        // TODO: Hitung pengurangan damage berdasarkan defense; pastikan currentHp tidak < 0
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    public void heal(int amount) {
        // TODO: Validasi amount > 0; pastikan currentHp tidak melebihi maxHp
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    public void reduceCooldown() {
        // TODO: Kurangi skillCooldownRemaining sebesar 1 jika > 0
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    // Method abstrak yang wajib di-override oleh setiap subclass
    public abstract void performBasicAttack(BattleCharacter target);

    public abstract void performSpecialSkill(BattleCharacter target) throws SkillOnCooldownException;

    public abstract String getStatusSummary();
}
