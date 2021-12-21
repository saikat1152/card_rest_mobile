package com.jbl.t24.rest.api.common.model;

import java.time.LocalDate;

public interface RemitterInfoFilter {

	String getRemittanceUniqueId();

	String getExchangeHouseName();

	String getFtRef();

	String getBranchCode();

	Double getAmountInBDT();

	LocalDate getCreditedDate();

}
