package com.jbl.api.rest.mobile.common.model;

import java.util.List;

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
	private List<MiniStatement> statementDetails;
	private int responseCode;
	private boolean isValid = true;
}
