package com.jbl.api.bangla.qr.model;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
public class CardEnqInfo {
    private static final long serialVersionUID = 1L;
	private int cardRequestId;
	private String jwtUserName;
	private String cardNo;
	private String ofsRequest;
	private String ofsResponse;
	private String ip;
	private String hostName;
	private int cardStatus;
	private String sentResponse;
	// @CreationTimestamp
	// 
	// private Timestamp requestAt;
	// 
	// private Timestamp responseAt;
}
