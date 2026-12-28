package com.battlearena.strategy;

import com.battlearena.model.BattleCharacter;
import java.util.List;

/**
 * Interface Strategy Pattern untuk menentukan taktik AI lawan secara dinamis.
 */
public interface CombatAIStrategy {

    void decideAction(BattleCharacter aiCharacter, List<BattleCharacter> opponents);

    String getStrategyName();
}
