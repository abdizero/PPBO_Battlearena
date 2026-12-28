package com.battlearena.exception;

/**
 * Checked exception yang dilempar saat karakter SpellCaster mencoba merapal mantra
 * namun currentMana lebih kecil daripada biaya mana mantra.
 */
public class InsufficientManaException extends Exception {

    public InsufficientManaException(String message) {
        super(message);
    }
}
