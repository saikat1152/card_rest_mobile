package com.jbl.api.bangla.qr.model.dto;

import jakarta.validation.constraints.NotNull;

// process  status
// 1 = just initiated
// 3 = failed

public record BanglaQrFtReq(
    @NotNull(message = "Tx Unique ID must be present")
    String txRefNum,
    @NotNull(message = "Credit Account Number Cannot be null")
    String creditAccountNo,
    String amount,
    String fiCode,
    String fiName,
    String rrnCode,
    String qrTxType,
    String desc,
    String txDate,
    int processStatus
) {
} 
