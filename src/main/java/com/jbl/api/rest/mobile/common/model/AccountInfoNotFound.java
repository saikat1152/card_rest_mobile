package com.jbl.api.rest.mobile.common.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AccountInfoNotFound {

	private String message;
	private int responseCode;
	private boolean isValid;

	public AccountInfoNotFound(String message, int responseCode, boolean isValid) {
		this.message = message;
		this.responseCode = responseCode;
		this.isValid = isValid;
	}
}
