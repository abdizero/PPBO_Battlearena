package com.battlearena.ui;

import com.battlearena.capability.SpellCaster;
import com.battlearena.controller.BattleArena;
import com.battlearena.exception.InsufficientManaException;
import com.battlearena.exception.SkillOnCooldownException;
import com.battlearena.model.Archer;
import com.battlearena.model.BattleCharacter;
import com.battlearena.model.BattleItem;
import com.battlearena.model.HealthPotion;
import com.battlearena.model.Mage;
import com.battlearena.model.ManaElixir;
import com.battlearena.model.Warrior;
import com.battlearena.strategy.AggressiveStrategy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Antarmuka pengguna berbasis CLI (Modul 3 Praktikum PBO) untuk menjalankan
 * Turn-Based RPG Battle Arena Engine di Apache NetBeans.
 */
public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("============================================================");
            System.out.println("         TURN-BASED RPG BATTLE ARENA ENGINE (PBO)           ");
            System.out.println("============================================================");
            System.out.println("1. Mulai Pertarungan Standar (3 vs 3)");
            System.out.println("2. Kustomisasi Nama Tim & Mulai Pertarungan");
            System.out.println("0. Keluar");
            System.out.print("Pilih menu [0-2]: ");

            String choice = scanner.nextLine().trim();
            if (choice.isEmpty()) {
                System.out.println("[!] Input tidak boleh kosong. Silakan pilih menu.");
                continue;
            }

            switch (choice) {
                case "1":
                    BattleArena defaultArena = createStandardArena("Arthas", "Lyra", "Kaelen");
                    runBattleLoop(defaultArena, scanner);
                    break;
                case "2":
                    String warriorName = readNonEmptyInput(scanner, "Nama Warrior Anda (default: Arthas): ", "Arthas");
                    String mageName = readNonEmptyInput(scanner, "Nama Mage Anda (default: Lyra): ", "Lyra");
                    String archerName = readNonEmptyInput(scanner, "Nama Archer Anda (default: Kaelen): ", "Kaelen");
                    BattleArena customArena = createStandardArena(warriorName, mageName, archerName);
                    runBattleLoop(customArena, scanner);
                    break;
                case "0":
                    running = false;
                    System.out.println("Terima kasih telah menggunakan Battle Arena Engine!");
                    break;
                default:
                    System.out.println("[!] Pilihan tidak dikenali. Masukkan angka 0, 1, atau 2.");
                    break;
            }
        }

        scanner.close();
    }

    private static BattleArena createStandardArena(String warriorName, String mageName, String archerName) {
        BattleArena arena = new BattleArena("Colosseum Muria", new AggressiveStrategy());

        // Tim Player
        Warrior playerWarrior = new Warrior("P-WAR-01", warriorName, 140, 22, 25);
        playerWarrior.addItem(new HealthPotion("ITM-HP-01", "Health Potion", 45));
        playerWarrior.addItem(new ManaElixir("ITM-MP-01", "Mana Elixir", 35)); // Untuk uji Skenario 2 A1

        Mage playerMage = new Mage("P-MAG-01", mageName, 100, 20, 80);
        playerMage.addItem(new HealthPotion("ITM-HP-02", "Health Potion", 40));
        playerMage.addItem(new ManaElixir("ITM-MP-02", "Mana Elixir", 40));

        Archer playerArcher = new Archer("P-ARC-01", archerName, 110, 24, 0.35);
        playerArcher.addItem(new HealthPotion("ITM-HP-03", "Health Potion", 40));

        arena.addPlayerCharacter(playerWarrior);
        arena.addPlayerCharacter(playerMage);
        arena.addPlayerCharacter(playerArcher);

        // Tim Lawan (AI Controller)
        Warrior enemyWarrior = new Warrior("E-WAR-01", "Iron Golem", 135, 20, 20);
        enemyWarrior.addItem(new HealthPotion("E-ITM-01", "Enemy Potion", 40));

        Mage enemyMage = new Mage("E-MAG-01", "Shadow Warlock", 95, 18, 70);
        enemyMage.addItem(new HealthPotion("E-ITM-02", "Enemy Potion", 35));

        Archer enemyArcher = new Archer("E-ARC-01", "Dark Ranger", 105, 22, 0.30);
        enemyArcher.addItem(new HealthPotion("E-ITM-03", "Enemy Potion", 35));

        arena.addEnemyCharacter(enemyWarrior);
        arena.addEnemyCharacter(enemyMage);
        arena.addEnemyCharacter(enemyArcher);

        return arena;
    }

    private static void runBattleLoop(BattleArena arena, Scanner scanner) {
        System.out.println(">>> Pertarungan dimulai di " + arena.getArenaName() + "! <<<");

        while (!arena.isBattleOver()) {
            displayArenaStatus(arena);

            // Giliran Tim Player
            System.out.println("--- GILIRAN PLAYER (Turn " + arena.getTurnCount() + ") ---");
            for (BattleCharacter hero : arena.getPlayerTeam()) {
                if (!hero.isAlive() || arena.isBattleOver()) {
                    continue;
                }
                if (hero.hasActiveEffect("STUN")) {
                    int stunTurns = hero.getActiveEffects().getOrDefault("STUN", 0);
                    arena.recordEntry(hero.getName() + " terkena STUN (sisa " + stunTurns + " turn) dan melewatkan giliran!");
                    System.out.println(">> " + arena.getLastLog());
                    continue;
                }
                handlePlayerCharacterTurn(arena, hero, scanner);
            }

            if (arena.isBattleOver()) {
                break;
            }

            // Giliran Tim AI
            System.out.println("--- GILIRAN AI CONTROLLER (Turn " + arena.getTurnCount() + ") ---");
            for (BattleCharacter enemy : arena.getEnemyTeam()) {
                if (!enemy.isAlive() || arena.isBattleOver()) {
                    continue;
                }
                arena.executeAITurn(enemy);
                System.out.println(">> " + arena.getLastLog());
            }

            // Proses efek status berkala & pengurangan cooldown di akhir siklus giliran
            List<String> statusLogs = arena.processTurnEffects();
            if (!statusLogs.isEmpty()) {
                System.out.println("--- EFEK STATUS AKHIR TURN " + arena.getTurnCount() + " ---");
                for (String log : statusLogs) {
                    System.out.println(">> " + log);
                }
            }

            if (!arena.isBattleOver()) {
                arena.nextTurn();
            }
        }

        // Akhir Pertarungan
        displayArenaStatus(arena);
        System.out.println("============================================================");
        if (arena.isEnemyTeamDefeated()) {
            System.out.println("        SELAMAT! TIM PLAYER MEMENANGKAN PERTARUNGAN!        ");
        } else {
            System.out.println("          TIM PLAYER KALAH! AI CONTROLLER MENANG!           ");
        }
        System.out.println("============================================================");
        System.out.print("Tampilkan seluruh riwayat BattleLog? (y/n): ");
        String showAll = scanner.nextLine().trim();
        if ("y".equalsIgnoreCase(showAll)) {
            System.out.println("--- RIWAYAT LENGKAP BATTLE LOG ---");
            for (String entry : arena.getFormattedLogs()) {
                System.out.println(entry);
            }
        }
        System.out.println();
    }

    private static void handlePlayerCharacterTurn(BattleArena arena, BattleCharacter hero, Scanner scanner) {
        boolean actionCompleted = false;

        while (!actionCompleted && !arena.isBattleOver()) {
            System.out.println("Karakter Aktif: " + hero.getStatusSummary());
            System.out.println("Pilih Aksi:");
            System.out.println("1. Serangan Dasar (Basic Attack)");
            if (hero instanceof SpellCaster) {
                System.out.println("2. Rapal Mantra (Cast Spell: Fireball - " + Mage.SPELL_MANA_COST + " MP, efek BURN 2 turn)");
            } else if (hero instanceof Warrior) {
                System.out.println("2. Special Skill (Shield Bash - 1.5x ATK, efek STUN 1 turn)");
            } else if (hero instanceof Archer) {
                System.out.println("2. Special Skill (Poison Arrow - 1.6x ATK, efek POISON 2 turn)");
            } else {
                System.out.println("2. Special Skill (" + hero.getClass().getSimpleName() + ")");
            }
            System.out.println("3. Gunakan Item (" + hero.getInventory().size() + " tersedia)");
            System.out.println("4. Lihat Log Pertarungan Terakhir");
            System.out.print("Pilihan [1-4]: ");

            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("[!] Input tidak boleh kosong.");
                continue;
            }

            switch (input) {
                case "1": {
                    BattleCharacter target = selectLivingTarget(arena.getEnemyTeam(), scanner);
                    if (target != null) {
                        arena.executeBasicAttack(hero, target);
                        System.out.println(">> " + arena.getLastLog());
                        actionCompleted = true;
                    }
                    break;
                }
                case "2": {
                    BattleCharacter target = selectLivingTarget(arena.getEnemyTeam(), scanner);
                    if (target != null) {
                        try {
                            arena.executeSkill(hero, target);
                            System.out.println(">> " + arena.getLastLog());
                            actionCompleted = true;
                        } catch (InsufficientManaException | SkillOnCooldownException ex) {
                            System.out.println("[GAGAL] " + ex.getMessage());
                            System.out.println("Silakan pilih aksi lain.");
                        }
                    }
                    break;
                }
                case "3": {
                    List<BattleItem> items = hero.getInventory();
                    if (items.isEmpty()) {
                        System.out.println("[!] Inventory " + hero.getName() + " kosong.");
                        break;
                    }
                    System.out.println("Daftar Item:");
                    for (int i = 0; i < items.size(); i++) {
                        System.out.println((i + 1) + ". " + items.get(i).getItemName());
                    }
                    System.out.println("0. Kembali");
                    System.out.print("Pilih nomor item: ");
                    int itemIndex = readMenuNumber(scanner);
                    if (itemIndex == 0) {
                        break;
                    }
                    if (itemIndex < 1 || itemIndex > items.size()) {
                        System.out.println("[!] Nomor item tidak valid.");
                        break;
                    }
                    BattleItem selectedItem = items.get(itemIndex - 1);
                    try {
                        arena.executeUseItem(hero, selectedItem);
                        System.out.println(">> " + arena.getLastLog());
                        actionCompleted = true;
                    } catch (IllegalStateException ex) {
                        System.out.println("[GAGAL] " + ex.getMessage());
                        System.out.println("Silakan pilih item atau aksi lain.");
                    }
                    break;
                }
                case "4":
                    printRecentLogs(arena, 8);
                    break;
                default:
                    System.out.println("[!] Pilihan tidak valid. Masukkan angka 1 hingga 4.");
                    break;
            }
        }
    }

    private static BattleCharacter selectLivingTarget(List<BattleCharacter> enemies, Scanner scanner) {
        List<BattleCharacter> living = new ArrayList<>();
        for (BattleCharacter c : enemies) {
            if (c.isAlive()) {
                living.add(c);
            }
        }
        if (living.isEmpty()) {
            return null;
        }
        System.out.println("Pilih Target Lawan:");
        for (int i = 0; i < living.size(); i++) {
            BattleCharacter target = living.get(i);
            String statusText = formatStatusWithTurns(target);
            System.out.println((i + 1) + ". " + target.getName()
                    + " [" + target.getClass().getSimpleName() + "] "
                    + renderBar(target.getCurrentHp(), target.getMaxHp(), 10)
                    + " " + target.getCurrentHp() + "/" + target.getMaxHp() + " HP"
                    + (statusText.isEmpty() ? "" : " | Status: " + statusText));
        }
        System.out.println("0. Batal");
        System.out.print("Target [0-" + living.size() + "]: ");

        int idx = readMenuNumber(scanner);
        if (idx == 0) {
            return null;
        }
        if (idx < 1 || idx > living.size()) {
            System.out.println("[!] Pilihan target tidak valid.");
            return null;
        }
        return living.get(idx - 1);
    }

    private static void displayArenaStatus(BattleArena arena) {
        System.out.println("================ STATUS ARENA (TURN " + arena.getTurnCount() + ") ================");
        System.out.println("[TIM PLAYER]");
        for (BattleCharacter c : arena.getPlayerTeam()) {
            printCharacterBar(c);
        }
        System.out.println("[TIM AI CONTROLLER - Strategi Aktif: " + arena.getActiveAIStrategy().getStrategyName() + "]");
        for (BattleCharacter c : arena.getEnemyTeam()) {
            printCharacterBar(c);
        }
        System.out.println("==========================================================");
    }

    private static void printCharacterBar(BattleCharacter c) {
        String state = c.isAlive() ? "" : " [GUGUR]";
        StringBuilder line = new StringBuilder();
        line.append(String.format("  %-14s (%-7s) HP %s %3d/%3d",
                c.getName(), c.getClass().getSimpleName(),
                renderBar(c.getCurrentHp(), c.getMaxHp(), 10),
                c.getCurrentHp(), c.getMaxHp()));
        if (c instanceof SpellCaster) {
            SpellCaster sc = (SpellCaster) c;
            line.append(String.format(" | MP %3d/%3d", sc.getCurrentMana(), sc.getMaxMana()));
        }
        line.append(" | CD:").append(c.getCurrentCooldown());
        String statusText = formatStatusWithTurns(c);
        if (!statusText.isEmpty()) {
            line.append(" | Status: ").append(statusText);
        }
        line.append(state);
        System.out.println(line.toString());
    }

    private static String formatStatusWithTurns(BattleCharacter c) {
        Map<String, Integer> effects = c.getActiveEffects();
        if (effects.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> entry : effects.entrySet()) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(entry.getKey()).append(" (").append(entry.getValue()).append(" turn)");
        }
        return sb.toString();
    }

    private static String renderBar(int current, int max, int width) {
        int filled = max > 0 ? (int) Math.round((double) current / max * width) : 0;
        filled = Math.max(0, Math.min(width, filled));
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < width; i++) {
            sb.append(i < filled ? '#' : '-');
        }
        sb.append("]");
        return sb.toString();
    }

    private static void printRecentLogs(BattleArena arena, int count) {
        List<String> logs = arena.getFormattedLogs();
        int start = Math.max(0, logs.size() - count);
        System.out.println("--- LOG PERTARUNGAN TERBARU ---");
        for (int i = start; i < logs.size(); i++) {
            System.out.println("  " + logs.get(i));
        }
    }

    private static String readNonEmptyInput(Scanner scanner, String prompt, String defaultValue) {
        System.out.print(prompt);
        String line = scanner.nextLine().trim();
        return line.isEmpty() ? defaultValue : line;
    }

    private static int readMenuNumber(Scanner scanner) {
        String raw = scanner.nextLine().trim();
        if (raw.isEmpty()) {
            return -1;
        }
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            return -1;
        }
    }
}
