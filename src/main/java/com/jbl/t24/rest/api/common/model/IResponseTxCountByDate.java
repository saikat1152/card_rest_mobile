package com.jbl.t24.rest.api.common.model;

public interface IResponseTxCountByDate {

	String getExchangeHouseName();

	String getCoveredAccount();

	int getNumberOfTransaction();

	Double getAmountInBDT();

}
