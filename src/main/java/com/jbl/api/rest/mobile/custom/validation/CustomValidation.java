package com.jbl.api.rest.mobile.custom.validation;

public class CustomValidation {

	public boolean isBlankString(String string) {
		return string == null || string.trim().isEmpty();
	}

	public boolean isBlankDouble(Double doubleValue) {
		return doubleValue == null || doubleValue <= 0;
	}

	public boolean isRequiredLength(String string, int length) {

		String trimString = string.trim();

		return (trimString.length() == length);
	}

	public boolean isAccountLengthValid(String string) {

		String trimString = string.trim();

		int strLength = trimString.length();

		if (strLength == 12 || strLength == 13 || strLength == 14 || strLength == 16) {
			return true;
		} else {
			return false;
		}

	}
}
