package com.jbl.api.bangla.qr.enums;

public enum FtStatus {

    SUCCESS(1),
    FAILED(0);

    private final int value;

    FtStatus(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

}
