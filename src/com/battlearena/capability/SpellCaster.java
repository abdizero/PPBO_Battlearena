package com.battlearena.capability;

import com.battlearena.exception.InsufficientManaException;
import com.battlearena.exception.SkillOnCooldownException;
import com.battlearena.model.BattleCharacter;

/**
 * Kontrak perilaku (can-do) khusus untuk karakter yang memiliki sistem mana
 * dan dapat merapal mantra (diimplementasikan oleh Mage).
 */
public interface SpellCaster {

    int getCurrentMana();

    int getMaxMana();

    void restoreMana(int amount);

    void castSpell(BattleCharacter target)
            throws InsufficientManaException, SkillOnCooldownException;
}
