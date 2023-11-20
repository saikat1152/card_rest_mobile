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
public class SanchaypatraTxnVerify {

	@JsonSerialize(using = LocalDateSerializer.class)
	@JsonDeserialize(using = LocalDateDeserializer.class)


	private LocalDate transactionDate;
	private Double amount = 0.00;
	private String debitAccount;
	private String chequeNo;
	private String debitBrCode;
	private String debitAccountTitle;
	private String debitAccountMobile;
	private String creditAccount;
	private String creditBrCode;
	private String creditAccountTitle;
	private String nId;
	private String message;
	private int responseCode;
	private boolean isValid;

}
