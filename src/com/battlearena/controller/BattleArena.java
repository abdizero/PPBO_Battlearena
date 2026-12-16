package com.battlearena.controller;

import com.battlearena.capability.SpellCaster;
import com.battlearena.capability.StatusEffectable;
import com.battlearena.exception.InsufficientManaException;
import com.battlearena.exception.SkillOnCooldownException;
import com.battlearena.model.BattleCharacter;
import com.battlearena.model.BattleItem;
import com.battlearena.strategy.CombatAIStrategy;
import java.util.ArrayList;
import java.util.List;

/**
 * Kelas pengendali (Orkestrator) yang mengelola tim karakter, giliran,
 * polimorfisme lintas objek, serta eksekusi Strategy Pattern.
 */
public class BattleArena {

    private final String arenaName;
    private final List<BattleCharacter> combatants; // Relasi Aggregation
    private final List<String> battleLogs;          // Relasi Composition (terikat siklus hidup sesi arena)
    private CombatAIStrategy activeAIStrategy;
    private int currentTurn;

    public BattleArena(String arenaName, CombatAIStrategy defaultAIStrategy) {
        this.arenaName = arenaName;
        this.combatants = new ArrayList<>();
        this.battleLogs = new ArrayList<>();
        this.activeAIStrategy = defaultAIStrategy;
        this.currentTurn = 1;
    }

    public String getArenaName() {
        return arenaName;
    }

    public int getCurrentTurn() {
        return currentTurn;
    }

    public void registerCombatant(BattleCharacter character) {
        // TODO: Validasi karakter tidak null dan belum terdaftar
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    public void setAIStrategy(CombatAIStrategy strategy) {
        this.activeAIStrategy = strategy;
    }

    public void recordLog(String message) {
        // TODO: Simpan catatan aktivitas giliran ke battleLogs
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    // Skenario Polimorfisme 1: Eksekusi serangan dasar seragam untuk semua turunan BattleCharacter
    public void executeBasicTurn(BattleCharacter actor, BattleCharacter target) {
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    // Eksekusi special skill polimorfik dengan propagasi Custom Exception
    public void executeSpecialSkill(BattleCharacter actor, BattleCharacter target)
            throws SkillOnCooldownException {
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    // Eksekusi sihir melalui kontrak interface SpellCaster
    public void executeSpellCast(SpellCaster caster, String spellName, BattleCharacter target)
            throws InsufficientManaException, SkillOnCooldownException {
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    // Skenario Polimorfisme 2: Penerapan berbagai turunan BattleItem secara seragam
    public void useItemOnCharacter(BattleItem item, BattleCharacter target) {
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    // Skenario Polimorfisme 3: Pemrosesan efek status seluruh entitas StatusEffectable
    public void processAllStatusEffects() {
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    // Eksekusi Strategy Pattern secara dinamis untuk giliran AI lawan
    public void executeEnemyTurn(BattleCharacter enemy, List<BattleCharacter> opponentTeam)
            throws InsufficientManaException, SkillOnCooldownException {
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    public List<String> generateArenaStatusReport() {
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }
}
