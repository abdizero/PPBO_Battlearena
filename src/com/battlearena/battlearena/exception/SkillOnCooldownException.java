package com.battlearena.exception;

/**
 * Checked exception yang dilempar saat karakter mencoba menggunakan special skill
 * atau mantra ketika currentCooldown masih lebih besar dari 0.
 */
public class SkillOnCooldownException extends Exception {

    public SkillOnCooldownException(String message) {
        super(message);
    }
}
