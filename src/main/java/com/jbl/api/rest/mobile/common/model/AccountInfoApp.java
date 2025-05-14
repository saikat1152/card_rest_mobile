package com.jbl.api.rest.mobile.common.model;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class AccountInfoApp {

	private String message;
	private int responseCode;
	private boolean isValid;
	private String accountNo;
	private String leagcyAccountNo;
	private String accountTitle;
	private String coCode;
	private String coName;
	private Double balance = 0.00;
	private String accountCategoryCode;
	private String accountCategoryDescription;
	private boolean isSMSAlertActive;
	private String CustomerID;
	private String gender;
	private String emailAddress;
}
