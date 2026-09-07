package com.jbl.api.bangla.qr.common.model;

import java.sql.Timestamp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Product-agnostic result of parsing a CBS FT OFS response. Carries no
 * transport/JSON concerns (no HttpStatus, no ResponseEntity) - the calling
 * FT handler service maps this into whatever response DTO its endpoint uses.
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Setter
@Getter
@ToString
public class FtResponseWrapper {

    private String message;
    private int responseCode;
    private int ftStatus;
    private String additionalInfo;
    private String ftRef;
    private String uniqueOperationTransactionId;
    private Timestamp cbsHittingTime;

}
