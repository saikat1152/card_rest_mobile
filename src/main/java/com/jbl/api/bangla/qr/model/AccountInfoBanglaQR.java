package com.jbl.api.bangla.qr.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class AccountInfoBanglaQR {

     private static final long serialVersionUID = 1L;

	private int accountRequestId;

	private String jwtUserName;

    private String accountNo;

	private String ofsRequest;

	private String ofsResponse;

	private String ip;

	private String hostName;

	private String sentResponse;

}
