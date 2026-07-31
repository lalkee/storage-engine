package com.milan.transaction.recovery;

public enum LogRecordType {
    CHECKPOINT(0),
    START(1),
    COMMIT(2),
    ROLLBACK(3),
    SETINT(4),
    SETSTRING(5);

    private final int value;

    LogRecordType(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public static LogRecordType fromInt(int value) {
        for (LogRecordType type : values()) {
            if (type.getValue() == value) return type;
        }
        throw new IllegalArgumentException("Invalid log record type: " + value);
    }
}
