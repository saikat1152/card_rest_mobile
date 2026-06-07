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
public class CardInfoDetails {

    private String message;
	private int responseCode;
	private boolean isValid;
	private String cardNo;
    private String cardType;
    private String cardName;
    private String cellPhoneNo;
    private String nidNumber;
    private String coCode;
    private String type;
    private String cardStatus;
    private String kycStatus;

    // @JsonSerialize(using = LocalDateSerializer.class)
	// @JsonDeserialize(using = LocalDateDeserializer.class)
	// private LocalDate issueDate;
    
    private String issueDate;

    // @JsonSerialize(using = LocalDateSerializer.class)
	// @JsonDeserialize(using = LocalDateDeserializer.class)
	// private LocalDate expiryDate;

    private String expiryDate;
}
