package com.battlearena.exception;

/**
 * Dilempar saat karakter mencoba mengeksekusi special skill atau sihir
 * yang masih berada dalam masa tunggu (cooldown).
 */
public class SkillOnCooldownException extends Exception {

    public SkillOnCooldownException(String message) {
        super(message);
    }
}
