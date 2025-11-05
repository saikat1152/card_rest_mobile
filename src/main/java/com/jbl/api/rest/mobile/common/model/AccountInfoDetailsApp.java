package com.jbl.api.rest.mobile.common.model;

import java.time.LocalDate;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class AccountInfoDetailsApp {

	private String message;
	private int responseCode;
	private boolean isValid;
	private String accountNo;
	private String leagcyAccountNo;
	private String accountTitle;
	private String coCode;
	private String coName;
	private Double balance;
	private String accountCategoryCode;
	private String accountCategoryDescription;
	private String mobileNo;
	private String fatherName;
	private String motherName;
	private boolean isSMSAlertActive;
	private String presentAddress;
	private String permanenetAddress;
	private String nationalIdIdDoc;
	private String nationalIdAssociate;
	private String nationalIdConvertedFromCBS;
	private String accountMarker;
	private String CustomerID;
	private String gender;
	private String emailAddress;

	@JsonSerialize(using = LocalDateSerializer.class)
	@JsonDeserialize(using = LocalDateDeserializer.class)
	private LocalDate dateOfBirth;
}
