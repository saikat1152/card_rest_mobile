package com.jbl.api.rest.mobile.common.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
public class AccountMarkerResponse {

	private String message;
	private int responseCode;
	private String accountNo;
	private String markerType;
}
