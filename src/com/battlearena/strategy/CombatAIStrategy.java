package com.battlearena.strategy;

import com.battlearena.exception.InsufficientManaException;
import com.battlearena.exception.SkillOnCooldownException;
import com.battlearena.model.BattleCharacter;
import java.util.List;

/**
 * Interface Design Pattern (Strategy) untuk menentukan perilaku AI lawan secara dinamis.
 */
public interface CombatAIStrategy {

    void decideAction(BattleCharacter aiCharacter, List<BattleCharacter> opponentTeam)
            throws InsufficientManaException, SkillOnCooldownException;

    String getStrategyName();
}
