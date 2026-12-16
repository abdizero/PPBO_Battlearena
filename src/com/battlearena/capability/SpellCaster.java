package com.battlearena.capability;

import com.battlearena.exception.InsufficientManaException;
import com.battlearena.exception.SkillOnCooldownException;
import com.battlearena.model.BattleCharacter;

/**
 * Kontrak perilaku (can-do) khusus untuk karakter yang memiliki sistem mana
 * dan mampu melancarkan serangan sihir.
 */
public interface SpellCaster {

    void castSpell(String spellName, BattleCharacter target)
            throws InsufficientManaException, SkillOnCooldownException;

    int getCurrentMana();

    int getMaxMana();

    void restoreMana(int amount);
}
