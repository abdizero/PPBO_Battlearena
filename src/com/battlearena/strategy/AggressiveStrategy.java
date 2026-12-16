package com.battlearena.strategy;

import com.battlearena.exception.InsufficientManaException;
import com.battlearena.exception.SkillOnCooldownException;
import com.battlearena.model.BattleCharacter;
import java.util.List;

/**
 * Strategi AI ofensif: memprioritaskan serangan terbesar ke lawan dengan HP terendah.
 */
public class AggressiveStrategy implements CombatAIStrategy {

    @Override
    public void decideAction(BattleCharacter aiCharacter, List<BattleCharacter> opponentTeam)
            throws InsufficientManaException, SkillOnCooldownException {
        // TODO: Pilih target dengan HP terendah lalu eksekusi skill/spell/basic attack
        throw new UnsupportedOperationException("TODO: Implementasi di Praktikum");
    }

    @Override
    public String getStrategyName() {
        return "AGGRESSIVE_STRATEGY";
    }
}
