package com.battlearena.controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Entitas pencatat riwayat aksi pertarungan (Relasi Composition dengan BattleArena).
 */
public class BattleLog {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final String logId;
    private final String timestamp;
    private final String message;

    public BattleLog(String logId, String message) {
        if (logId == null || logId.trim().isEmpty()) {
            throw new IllegalArgumentException("logId tidak boleh kosong.");
        }
        if (message == null || message.trim().isEmpty()) {
            throw new IllegalArgumentException("message log tidak boleh kosong.");
        }
        this.logId = logId.trim();
        this.timestamp = LocalDateTime.now().format(FORMATTER);
        this.message = message.trim();
    }

    public String getLogId() {
        return logId;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String getMessage() {
        return message;
    }

    public String formatEntry() {
        return "[" + logId + " | " + timestamp + "] " + message;
    }

    @Override
    public String toString() {
        return formatEntry();
    }
}
