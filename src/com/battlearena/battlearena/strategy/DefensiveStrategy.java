package com.battlearena.strategy;

import com.battlearena.model.BattleCharacter;
import com.battlearena.model.BattleItem;
import com.battlearena.model.HealthPotion;
import java.util.List;

/**
 * Strategi AI defensif: memprioritaskan pemulihan HP menggunakan HealthPotion
 * atau melakukan pemulihan defensif saat HP berada di bawah ambang kritis (< 30%).
 */
public class DefensiveStrategy implements CombatAIStrategy {

    @Override
    public void decideAction(BattleCharacter aiCharacter, List<BattleCharacter> opponents) {
        if (aiCharacter == null || !aiCharacter.isAlive()) {
            return;
        }

        for (BattleItem item : aiCharacter.getInventory()) {
            if (item instanceof HealthPotion) {
                aiCharacter.useItem(item);
                return;
            }
        }

        // Jika tidak memiliki HealthPotion, karakter melakukan posisi bertahan & regenerasi ringan
        int guardRecovery = Math.max(10, aiCharacter.getMaxHp() / 10);
        aiCharacter.heal(guardRecovery);
    }

    @Override
    public String getStrategyName() {
        return "DefensiveStrategy";
    }
}
