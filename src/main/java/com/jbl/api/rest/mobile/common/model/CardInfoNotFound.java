package com.jbl.api.rest.mobile.common.model;

import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CardInfoNotFound {

    private HttpStatus status;
    private String message;
    private int responseCode;
    private boolean isValid;

    public CardInfoNotFound( String message, int responseCode, boolean isValid) {
        this.message = message;
        this.responseCode = responseCode;
        this.isValid = isValid;
    }

    public CardInfoNotFound(HttpStatus status, String message, int responseCode, boolean isValid) {
        this.status = status;
        this.message = message;
        this.responseCode = responseCode;
        this.isValid = isValid;
    }

}