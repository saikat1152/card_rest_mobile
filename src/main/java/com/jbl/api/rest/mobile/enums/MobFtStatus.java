package com.jbl.api.rest.mobile.enums;

public enum MobFtStatus {

	PENDING(1, "Pending"), 
	SUCCESS(2, "Success"), 
	FAILED(3, "Failed");

	private final int value;
	private final String text;

	MobFtStatus(int value, String text) {
		this.value = value;
		this.text = text;
	}

	public int getValue() {
		return value;
	}

	public String getText() {
		return text;
	}
}
