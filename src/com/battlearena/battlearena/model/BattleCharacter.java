package com.battlearena.model;

import com.battlearena.capability.StatusEffectable;
import com.battlearena.exception.SkillOnCooldownException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Abstract superclass untuk seluruh karakter pertarungan (Hierarki Inheritance 1).
 * Menerapkan enkapsulasi ketat: currentHp tidak memiliki setter langsung dan
 * hanya berubah melalui takeDamage(int) serta heal(int) dalam rentang [0 .. maxHp].
 */
public abstract class BattleCharacter implements StatusEffectable {

    private final String characterId;
    private String name;
    private int maxHp;
    private int currentHp;
    private int baseAttack;
    private int currentCooldown;
    private final List<BattleItem> inventory;
    private final Map<String, Integer> statusEffects;

    public BattleCharacter(String characterId, String name, int maxHp, int baseAttack) {
        if (characterId == null || characterId.trim().isEmpty()) {
            throw new IllegalArgumentException("characterId tidak boleh null atau kosong.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("name tidak boleh null atau kosong.");
        }
        if (maxHp <= 0) {
            throw new IllegalArgumentException("maxHp wajib bernilai > 0.");
        }
        if (baseAttack < 0) {
            throw new IllegalArgumentException("baseAttack wajib bernilai >= 0.");
        }

        this.characterId = characterId.trim();
        this.name = name.trim();
        this.maxHp = maxHp;
        this.currentHp = maxHp;
        this.baseAttack = baseAttack;
        this.currentCooldown = 0;
        this.inventory = new ArrayList<>();
        this.statusEffects = new LinkedHashMap<>();
    }

    public String getCharacterId() {
        return characterId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama karakter tidak boleh kosong.");
        }
        this.name = name.trim();
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getCurrentHp() {
        return currentHp;
    }

    public int getBaseAttack() {
        return baseAttack;
    }

    public int getCurrentCooldown() {
        return currentCooldown;
    }

    protected void setCooldown(int turns) {
        if (turns < 0) {
            throw new IllegalArgumentException("Cooldown tidak boleh negatif.");
        }
        this.currentCooldown = turns;
    }

    public void reduceCooldown() {
        if (this.currentCooldown > 0) {
            this.currentCooldown--;
        }
    }

    public List<BattleItem> getInventory() {
        return Collections.unmodifiableList(inventory);
    }

    public boolean isAlive() {
        return currentHp > 0;
    }

    public void takeDamage(int rawDamage) {
        if (rawDamage < 0) {
            throw new IllegalArgumentException("Damage tidak boleh bernilai negatif.");
        }
        this.currentHp = Math.max(0, this.currentHp - rawDamage);
    }

    public void heal(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Jumlah pemulihan HP wajib > 0.");
        }
        if (!isAlive()) {
            return;
        }
        this.currentHp = Math.min(this.maxHp, this.currentHp + amount);
    }

    public void addItem(BattleItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item tidak boleh null.");
        }
        this.inventory.add(item);
    }

    /**
     * Menggunakan item secara polimorfik lalu menghapusnya dari koleksi inventory.
     *
     * @param item item pertarungan yang dimiliki karakter
     */
    public void useItem(BattleItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item tidak boleh null.");
        }
        if (!this.inventory.contains(item)) {
            throw new IllegalArgumentException("Item tidak ditemukan di inventory " + this.name + ".");
        }
        item.applyEffect(this);
        this.inventory.remove(item);
    }

    @Override
    public void applyStatusEffect(String effectType, int durationTurns) {
        if (effectType == null || effectType.trim().isEmpty()) {
            throw new IllegalArgumentException("Jenis efek status tidak boleh kosong.");
        }
        if (durationTurns <= 0) {
            throw new IllegalArgumentException("Durasi efek status wajib > 0.");
        }
        String normalized = effectType.trim().toUpperCase();
        int existing = statusEffects.getOrDefault(normalized, 0);
        statusEffects.put(normalized, Math.max(existing, durationTurns));
    }

    @Override
    public void tickStatusEffects() {
        if (!isAlive()) {
            statusEffects.clear();
            return;
        }

        Iterator<Map.Entry<String, Integer>> iterator = statusEffects.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Integer> entry = iterator.next();
            String effect = entry.getKey();
            int remaining = entry.getValue();

            if ("BURN".equals(effect)) {
                takeDamage(8);
            } else if ("POISON".equals(effect)) {
                takeDamage(6);
            }

            remaining--;
            if (remaining <= 0) {
                iterator.remove();
            } else {
                entry.setValue(remaining);
            }
        }

        reduceCooldown();
    }

    @Override
    public boolean hasActiveEffect(String effectType) {
        if (effectType == null || effectType.trim().isEmpty()) {
            return false;
        }
        String normalized = effectType.trim().toUpperCase();
        return statusEffects.getOrDefault(normalized, 0) > 0;
    }

    public Map<String, Integer> getActiveEffects() {
        return Collections.unmodifiableMap(statusEffects);
    }

    public String getActiveEffectsSummary() {
        if (statusEffects.isEmpty()) {
            return "NONE";
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> entry : statusEffects.entrySet()) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(entry.getKey()).append("(").append(entry.getValue()).append(")");
        }
        return sb.toString();
    }

    public String getStatusSummary() {
        return String.format("%s [%s] | HP: %d/%d | ATK: %d | CD: %d | Status: %s | Item: %d",
                name, getClass().getSimpleName(), currentHp, maxHp, baseAttack,
                currentCooldown, getActiveEffectsSummary(), inventory.size());
    }

    public abstract void basicAttack(BattleCharacter target);

    public abstract void specialSkill(BattleCharacter target) throws SkillOnCooldownException;
}
