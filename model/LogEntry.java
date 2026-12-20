package com.raspsu.app.model;

/* JADX INFO: loaded from: classes.dex */
public final class LogEntry {
    public final int level;
    public final String message;
    public final int seq;
    public final String tag;
    public final long timeMs;

    public LogEntry(int i, long j, int i2, String str, String str2) {
        this.seq = i;
        this.timeMs = j;
        this.level = i2;
        this.tag = str;
        this.message = str2;
    }

    public char levelChar() {
        switch (this.level) {
            case 1:
                return 'D';
            case 2:
            default:
                return 'I';
            case 3:
                return 'W';
            case 4:
                return 'E';
        }
    }

    public String levelName() {
        switch (this.level) {
            case 1:
                return "DEBUG";
            case 2:
            default:
                return "INFO";
            case 3:
                return "WARN";
            case 4:
                return "ERROR";
        }
    }

    public String wireFormat() {
        return this.seq + "|" + this.level + "|" + this.tag + "|" + this.message;
    }
}
