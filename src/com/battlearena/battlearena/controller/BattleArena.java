package com.battlearena.controller;

import com.battlearena.capability.SpellCaster;
import com.battlearena.capability.StatusEffectable;
import com.battlearena.exception.InsufficientManaException;
import com.battlearena.exception.SkillOnCooldownException;
import com.battlearena.model.Archer;
import com.battlearena.model.BattleCharacter;
import com.battlearena.model.BattleItem;
import com.battlearena.model.Mage;
import com.battlearena.model.Warrior;
import com.battlearena.strategy.AggressiveStrategy;
import com.battlearena.strategy.CombatAIStrategy;
import com.battlearena.strategy.DefensiveStrategy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Kelas pengendali (Orkestrator) yang mengelola siklus giliran pertarungan,
 * polimorfisme aksi & item, pemrosesan efek status, Strategy Pattern AI, serta BattleLog.
 */
public class BattleArena {

    private static final double CRITICAL_HP_THRESHOLD = 0.30;

    private final String arenaName;
    private int turnCount;
    private final List<BattleCharacter> playerTeam;
    private final List<BattleCharacter> enemyTeam;
    private final List<BattleLog> battleLogs; // Relasi Composition
    private CombatAIStrategy activeAIStrategy;

    public BattleArena(String arenaName, CombatAIStrategy defaultStrategy) {
        if (arenaName == null || arenaName.trim().isEmpty()) {
            throw new IllegalArgumentException("arenaName tidak boleh kosong.");
        }
        if (defaultStrategy == null) {
            throw new IllegalArgumentException("defaultStrategy tidak boleh null.");
        }
        this.arenaName = arenaName.trim();
        this.turnCount = 1;
        this.playerTeam = new ArrayList<>();
        this.enemyTeam = new ArrayList<>();
        this.battleLogs = new ArrayList<>();
        this.activeAIStrategy = defaultStrategy;
        recordEntry("Arena '" + this.arenaName + "' dimulai dengan strategi AI awal: "
                + defaultStrategy.getStrategyName());
    }

    public String getArenaName() {
        return arenaName;
    }

    public int getTurnCount() {
        return turnCount;
    }

    public CombatAIStrategy getActiveAIStrategy() {
        return activeAIStrategy;
    }

    public void setAIStrategy(CombatAIStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("Strategi AI tidak boleh null.");
        }
        this.activeAIStrategy = strategy;
    }

    public void addPlayerCharacter(BattleCharacter character) {
        if (character == null) {
            throw new IllegalArgumentException("Karakter tim Player tidak boleh null.");
        }
        playerTeam.add(character);
    }

    public void addEnemyCharacter(BattleCharacter character) {
        if (character == null) {
            throw new IllegalArgumentException("Karakter tim AI tidak boleh null.");
        }
        enemyTeam.add(character);
    }

    public List<BattleCharacter> getPlayerTeam() {
        return Collections.unmodifiableList(playerTeam);
    }

    public List<BattleCharacter> getEnemyTeam() {
        return Collections.unmodifiableList(enemyTeam);
    }

    public void recordEntry(String message) {
        String logId = String.format("LOG-%03d", battleLogs.size() + 1);
        battleLogs.add(new BattleLog(logId, "Turn " + turnCount + " - " + message));
    }

    public String getLastLog() {
        if (battleLogs.isEmpty()) {
            return "";
        }
        return battleLogs.get(battleLogs.size() - 1).formatEntry();
    }

    public List<String> getFormattedLogs() {
        List<String> formatted = new ArrayList<>();
        for (BattleLog log : battleLogs) {
            formatted.add(log.formatEntry());
        }
        return Collections.unmodifiableList(formatted);
    }

    public void executeBasicAttack(BattleCharacter actor, BattleCharacter target) {
        if (actor == null || !actor.isAlive()) {
            throw new IllegalStateException("Karakter penyerang tidak valid atau sudah gugur.");
        }
        if (actor.hasActiveEffect("STUN")) {
            int stunTurns = actor.getActiveEffects().getOrDefault("STUN", 0);
            recordEntry(actor.getName() + " terkena STUN (sisa " + stunTurns + " turn) dan melewatkan giliran!");
            return;
        }
        int hpBefore = target.getCurrentHp();
        int manaBefore = (actor instanceof SpellCaster) ? ((SpellCaster) actor).getCurrentMana() : 0;

        actor.basicAttack(target);

        int damageDealt = hpBefore - target.getCurrentHp();
        String critTag = (actor instanceof Archer && ((Archer) actor).wasLastAttackCritical())
                ? " [CRITICAL HIT!]"
                : "";
        String manaRegen = "";
        if (actor instanceof SpellCaster) {
            int gained = ((SpellCaster) actor).getCurrentMana() - manaBefore;
            if (gained > 0) {
                manaRegen = " | +" + gained + " MP";
            }
        }
        String koTag = !target.isAlive() ? " [GUGUR!]" : "";

        recordEntry(actor.getName() + " menggunakan [Basic Attack] ke " + target.getName()
                + " -> Damage: -" + damageDealt + " HP" + critTag + manaRegen
                + " | HP " + target.getName() + ": " + target.getCurrentHp() + "/" + target.getMaxHp() + koTag);
    }

    /**
     * Mengeksekusi aksi spesial / mantra secara polimorfik dengan propagasi Custom Exception.
     */
    public void executeSkill(BattleCharacter actor, BattleCharacter target)
            throws InsufficientManaException, SkillOnCooldownException {
        if (actor == null || !actor.isAlive()) {
            throw new IllegalStateException("Karakter penyerang tidak valid atau sudah gugur.");
        }
        if (actor.hasActiveEffect("STUN")) {
            int stunTurns = actor.getActiveEffects().getOrDefault("STUN", 0);
            recordEntry(actor.getName() + " terkena STUN (sisa " + stunTurns + " turn) dan tidak dapat menggunakan skill!");
            return;
        }

        int hpBefore = target.getCurrentHp();
        try {
            if (actor instanceof SpellCaster) {
                ((SpellCaster) actor).castSpell(target);
                int damageDealt = hpBefore - target.getCurrentHp();
                int burnTurns = target.getActiveEffects().getOrDefault("BURN", 0);
                String statusInfo = target.isAlive() && burnTurns > 0
                        ? " | Inflict Status: BURN (sisa " + burnTurns + " turn)"
                        : "";
                String koTag = !target.isAlive() ? " [GUGUR!]" : "";

                recordEntry(actor.getName() + " menggunakan [Cast Spell: Fireball] ke " + target.getName()
                        + " -> Damage: -" + damageDealt + " HP" + statusInfo
                        + " | HP " + target.getName() + ": " + target.getCurrentHp() + "/" + target.getMaxHp() + koTag);
            } else {
                actor.specialSkill(target);
                int damageDealt = hpBefore - target.getCurrentHp();
                String skillName = getSpecialSkillName(actor);
                String critTag = (actor instanceof Archer && ((Archer) actor).wasLastAttackCritical())
                        ? " [CRITICAL!]"
                        : "";
                String statusInfo = "";
                if (target.isAlive()) {
                    if (actor instanceof Warrior && target.hasActiveEffect("STUN")) {
                        int turns = target.getActiveEffects().getOrDefault("STUN", 0);
                        statusInfo = " | Inflict Status: STUN (sisa " + turns + " turn)";
                    } else if (actor instanceof Archer && target.hasActiveEffect("POISON")) {
                        int turns = target.getActiveEffects().getOrDefault("POISON", 0);
                        statusInfo = " | Inflict Status: POISON (sisa " + turns + " turn)";
                    }
                }
                String koTag = !target.isAlive() ? " [GUGUR!]" : "";

                recordEntry(actor.getName() + " menggunakan [" + skillName + "] ke " + target.getName()
                        + " -> Damage: -" + damageDealt + " HP" + critTag + statusInfo
                        + " | HP " + target.getName() + ": " + target.getCurrentHp() + "/" + target.getMaxHp() + koTag);
            }
        } catch (InsufficientManaException ex) {
            recordEntry("Gagal aksi (" + actor.getName() + "): " + ex.getMessage());
            throw ex;
        } catch (SkillOnCooldownException ex) {
            recordEntry("Gagal aksi (" + actor.getName() + "): " + ex.getMessage());
            throw ex;
        }
    }

    public void executeUseItem(BattleCharacter actor, BattleItem item) {
        if (actor == null || !actor.isAlive()) {
            throw new IllegalStateException("Karakter tidak valid atau sudah gugur.");
        }
        if (actor.hasActiveEffect("STUN")) {
            int stunTurns = actor.getActiveEffects().getOrDefault("STUN", 0);
            recordEntry(actor.getName() + " terkena STUN (sisa " + stunTurns + " turn) dan tidak dapat memakai item!");
            return;
        }
        int hpBefore = actor.getCurrentHp();
        int manaBefore = (actor instanceof SpellCaster) ? ((SpellCaster) actor).getCurrentMana() : 0;

        actor.useItem(item);

        int hpGain = actor.getCurrentHp() - hpBefore;
        String effectDetail = "";
        if (hpGain > 0) {
            effectDetail += "+" + hpGain + " HP";
        }
        if (actor instanceof SpellCaster) {
            int mpGain = ((SpellCaster) actor).getCurrentMana() - manaBefore;
            if (mpGain > 0) {
                effectDetail += (effectDetail.isEmpty() ? "" : ", ") + "+" + mpGain + " MP";
            }
        }
        if (effectDetail.isEmpty()) {
            effectDetail = "sudah penuh";
        }

        recordEntry(actor.getName() + " menggunakan item [" + item.getItemName() + "] (" + effectDetail + ")"
                + " | HP: " + actor.getCurrentHp() + "/" + actor.getMaxHp()
                + (actor instanceof SpellCaster
                        ? ", MP: " + ((SpellCaster) actor).getCurrentMana() + "/" + ((SpellCaster) actor).getMaxMana()
                        : ""));
    }

    /**
     * Mengevaluasi rasio HP karakter AI (< 30% -> DefensiveStrategy, else AggressiveStrategy)
     * lalu mendelegasikan keputusan aksi ke CombatAIStrategy aktif dan mencatat detail lengkap ke log.
     */
    public void executeAITurn(BattleCharacter aiCharacter) {
        if (aiCharacter == null || !aiCharacter.isAlive() || isPlayerTeamDefeated()) {
            return;
        }
        if (aiCharacter.hasActiveEffect("STUN")) {
            int stunTurns = aiCharacter.getActiveEffects().getOrDefault("STUN", 0);
            recordEntry("[AI] " + aiCharacter.getName() + " terkena STUN (sisa " + stunTurns + " turn) dan melewatkan giliran!");
            return;
        }

        double hpRatio = (double) aiCharacter.getCurrentHp() / aiCharacter.getMaxHp();
        if (hpRatio < CRITICAL_HP_THRESHOLD) {
            setAIStrategy(new DefensiveStrategy());
        } else {
            setAIStrategy(new AggressiveStrategy());
        }

        // Snapshot sebelum aksi AI untuk pencatatan log terperinci
        int aiHpBefore = aiCharacter.getCurrentHp();
        int aiItemCountBefore = aiCharacter.getInventory().size();
        int aiCooldownBefore = aiCharacter.getCurrentCooldown();
        int aiManaBefore = (aiCharacter instanceof SpellCaster) ? ((SpellCaster) aiCharacter).getCurrentMana() : 0;
        Map<BattleCharacter, Integer> playerHpBefore = new LinkedHashMap<>();
        for (BattleCharacter p : playerTeam) {
            playerHpBefore.put(p, p.getCurrentHp());
        }

        activeAIStrategy.decideAction(aiCharacter, playerTeam);

        if (activeAIStrategy instanceof DefensiveStrategy) {
            int healed = aiCharacter.getCurrentHp() - aiHpBefore;
            String actionUsed = (aiCharacter.getInventory().size() < aiItemCountBefore)
                    ? "Health Potion"
                    : "Defensive Guard";
            recordEntry("[AI | " + activeAIStrategy.getStrategyName() + "] " + aiCharacter.getName()
                    + " (HP kritis) menggunakan [" + actionUsed + "] -> Pulih +" + healed + " HP"
                    + " | HP: " + aiCharacter.getCurrentHp() + "/" + aiCharacter.getMaxHp());
        } else {
            BattleCharacter damagedTarget = null;
            int damageDealt = 0;
            for (Map.Entry<BattleCharacter, Integer> entry : playerHpBefore.entrySet()) {
                int diff = entry.getValue() - entry.getKey().getCurrentHp();
                if (diff > 0) {
                    damagedTarget = entry.getKey();
                    damageDealt = diff;
                    break;
                }
            }

            if (damagedTarget != null) {
                String actionUsed;
                String statusInfo = "";
                String critTag = (aiCharacter instanceof Archer && ((Archer) aiCharacter).wasLastAttackCritical())
                        ? " [CRITICAL!]"
                        : "";

                if (aiCharacter instanceof SpellCaster && ((SpellCaster) aiCharacter).getCurrentMana() < aiManaBefore) {
                    actionUsed = "Cast Spell: Fireball";
                    if (damagedTarget.isAlive() && damagedTarget.hasActiveEffect("BURN")) {
                        int turns = damagedTarget.getActiveEffects().getOrDefault("BURN", 0);
                        statusInfo = " | Inflict Status: BURN (sisa " + turns + " turn)";
                    }
                } else if (aiCharacter.getCurrentCooldown() > aiCooldownBefore) {
                    actionUsed = getSpecialSkillName(aiCharacter);
                    if (damagedTarget.isAlive()) {
                        if (aiCharacter instanceof Warrior && damagedTarget.hasActiveEffect("STUN")) {
                            int turns = damagedTarget.getActiveEffects().getOrDefault("STUN", 0);
                            statusInfo = " | Inflict Status: STUN (sisa " + turns + " turn)";
                        } else if (aiCharacter instanceof Archer && damagedTarget.hasActiveEffect("POISON")) {
                            int turns = damagedTarget.getActiveEffects().getOrDefault("POISON", 0);
                            statusInfo = " | Inflict Status: POISON (sisa " + turns + " turn)";
                        }
                    }
                } else {
                    actionUsed = "Basic Attack";
                }

                String koTag = !damagedTarget.isAlive() ? " [GUGUR!]" : "";
                recordEntry("[AI | " + activeAIStrategy.getStrategyName() + "] " + aiCharacter.getName()
                        + " menggunakan [" + actionUsed + "] ke " + damagedTarget.getName()
                        + " -> Damage: -" + damageDealt + " HP" + critTag + statusInfo
                        + " | HP " + damagedTarget.getName() + ": " + damagedTarget.getCurrentHp()
                        + "/" + damagedTarget.getMaxHp() + koTag);
            } else {
                recordEntry("[AI | " + activeAIStrategy.getStrategyName() + "] " + aiCharacter.getName()
                        + " mengakhiri giliran.");
            }
        }
    }

    /**
     * Memproses efek status berkala (BURN, POISON, STUN) dan pengurangan cooldown
     * pada seluruh entitas StatusEffectable di arena, serta mengembalikan log efek turn ini.
     */
    public List<String> processTurnEffects() {
        List<String> turnEffectLogs = new ArrayList<>();
        List<StatusEffectable> allEntities = new ArrayList<>();
        allEntities.addAll(playerTeam);
        allEntities.addAll(enemyTeam);

        for (StatusEffectable entity : allEntities) {
            BattleCharacter character = (BattleCharacter) entity;
            if (!character.isAlive()) {
                continue;
            }
            Map<String, Integer> beforeEffects = new LinkedHashMap<>(character.getActiveEffects());
            int hpBefore = character.getCurrentHp();

            entity.tickStatusEffects();

            int statusDamage = hpBefore - character.getCurrentHp();
            if (!beforeEffects.isEmpty()) {
                StringBuilder detail = new StringBuilder();
                for (String effect : beforeEffects.keySet()) {
                    if (detail.length() > 0) {
                        detail.append(", ");
                    }
                    int remaining = character.getActiveEffects().getOrDefault(effect, 0);
                    if (remaining > 0) {
                        detail.append(effect).append(" (sisa ").append(remaining).append(" turn)");
                    } else {
                        detail.append(effect).append(" (selesai)");
                    }
                }
                String dmgPart = statusDamage > 0 ? " -> Damage Status: -" + statusDamage + " HP" : "";
                String koTag = !character.isAlive() ? " [GUGUR!]" : "";
                recordEntry("[STATUS] " + character.getName() + ": " + detail.toString() + dmgPart
                        + " | HP: " + character.getCurrentHp() + "/" + character.getMaxHp() + koTag);
                turnEffectLogs.add(getLastLog());
            }
        }
        return turnEffectLogs;
    }

    private String getSpecialSkillName(BattleCharacter character) {
        if (character instanceof Warrior) {
            return "Shield Bash";
        }
        if (character instanceof Archer) {
            return "Poison Arrow";
        }
        if (character instanceof Mage) {
            return "Arcane Surge";
        }
        return "Special Skill";
    }

    public void nextTurn() {
        this.turnCount++;
    }

    public boolean isPlayerTeamDefeated() {
        for (BattleCharacter c : playerTeam) {
            if (c.isAlive()) {
                return false;
            }
        }
        return true;
    }

    public boolean isEnemyTeamDefeated() {
        for (BattleCharacter c : enemyTeam) {
            if (c.isAlive()) {
                return false;
            }
        }
        return true;
    }

    public boolean isBattleOver() {
        return isPlayerTeamDefeated() || isEnemyTeamDefeated();
    }
}
