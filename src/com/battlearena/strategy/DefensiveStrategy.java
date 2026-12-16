package com.battlearena.strategy;

import com.battlearena.exception.InsufficientManaException;
import com.battlearena.exception.SkillOnCooldownException;
import com.battlearena.model.BattleCharacter;
import java.util.List;

/**
 * Strategi AI defensif: memprioritaskan pemulihan HP/pertahanan saat HP kritis.
 */
public class DefensiveStrategy implements CombatAIStrategy {

    @Override
    public void decideAction(BattleCharacter aiCharacter, List<BattleCharacter> opponentTeam)
            throws InsufficientManaException, SkillOnCooldownException {
        // TODO: Cek apakah HP kritis; pakai HealthPotion atau mode bertahan jika tersedia
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    @Override
    public String getStrategyName() {
        return "DEFENSIVE_STRATEGY";
    }
}
