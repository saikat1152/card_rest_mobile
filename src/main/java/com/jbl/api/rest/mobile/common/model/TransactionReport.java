package com.jbl.api.rest.mobile.common.model;

import java.time.LocalDate;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TransactionReport {

	@JsonSerialize(using = LocalDateSerializer.class)
	@JsonDeserialize(using = LocalDateDeserializer.class)
	private LocalDate txnDate;
	private String transactionUniqueId;
	private String ftRef;
	private String debitAccNo;
	private String debitBranchCode;
	private String creditAccNo;
	private String creditBranchCode;
	private String creditAccName;
	private Double amount;
	private String txnNarrative;
}
