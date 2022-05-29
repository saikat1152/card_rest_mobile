package com.jbl.api.rest.mobile.common.model;

import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class MiniStatementResponse {

	private HttpStatus status;
	private String message;
	private String accountNumber;
	private int noOfTxnAvailable;
	private int responseCode;
}
