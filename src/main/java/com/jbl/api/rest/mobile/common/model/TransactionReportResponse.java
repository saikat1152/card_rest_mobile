package com.jbl.api.rest.mobile.common.model;

import java.util.List;

import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TransactionReportResponse {
	
	private HttpStatus status;
	private String message;
	private List<TransactionReport> statementDetails;
	private int noOfTxnAvailable = 0;
	private int responseCode;
}
