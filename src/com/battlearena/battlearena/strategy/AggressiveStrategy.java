package com.battlearena.strategy;

import com.battlearena.capability.SpellCaster;
import com.battlearena.exception.InsufficientManaException;
import com.battlearena.exception.SkillOnCooldownException;
import com.battlearena.model.BattleCharacter;
import java.util.List;

/**
 * Strategi AI ofensif: menyerang lawan yang masih hidup dengan HP terendah.
 * Melakukan fallback ke basicAttack() jika mana atau cooldown tidak tersedia.
 */
public class AggressiveStrategy implements CombatAIStrategy {

    @Override
    public void decideAction(BattleCharacter aiCharacter, List<BattleCharacter> opponents) {
        if (aiCharacter == null || !aiCharacter.isAlive() || opponents == null || opponents.isEmpty()) {
            return;
        }

        BattleCharacter lowestHpTarget = null;
        for (BattleCharacter opponent : opponents) {
            if (opponent != null && opponent.isAlive()) {
                if (lowestHpTarget == null || opponent.getCurrentHp() < lowestHpTarget.getCurrentHp()) {
                    lowestHpTarget = opponent;
                }
            }
        }

        if (lowestHpTarget == null) {
            return;
        }

        if (aiCharacter instanceof SpellCaster) {
            try {
                ((SpellCaster) aiCharacter).castSpell(lowestHpTarget);
                return;
            } catch (InsufficientManaException | SkillOnCooldownException ex) {
                // Fallback ke serangan dasar sesuai Skenario 3 Alternative Flow A1
                aiCharacter.basicAttack(lowestHpTarget);
                return;
            }
        }

        try {
            aiCharacter.specialSkill(lowestHpTarget);
        } catch (SkillOnCooldownException ex) {
            // Fallback ke serangan dasar jika skill masih cooldown
            aiCharacter.basicAttack(lowestHpTarget);
        }
    }

    @Override
    public String getStrategyName() {
        return "AggressiveStrategy";
    }
}
