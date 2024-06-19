package com.jbl.api.rest.mobile.common.model;

import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AccountStatementResponse {

	private HttpStatus status;
	private String message;
	private String statementData;
	private int responseCode;
}
