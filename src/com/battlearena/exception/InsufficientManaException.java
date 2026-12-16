package com.battlearena.exception;

/**
 * Dilempar saat karakter bertipe SpellCaster mencoba menggunakan sihir
 * namun jumlah mana saat ini tidak mencukupi.
 */
public class InsufficientManaException extends Exception {

    public InsufficientManaException(String message) {
        super(message);
    }
}
