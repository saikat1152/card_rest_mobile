package com.jbl.api.bangla.qr.model.dto;

import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

@NoArgsConstructor
@SuperBuilder
@Setter
@Getter
@ToString(callSuper = true)
public class BanglaQrFtRes extends FtTxResponse {
    private String ofsRequest;
    private String ofsResponse;
    private String txType;
    private String debitAccNo;
}