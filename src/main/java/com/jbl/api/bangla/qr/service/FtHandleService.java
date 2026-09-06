package com.jbl.api.bangla.qr.service;

import java.sql.Timestamp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.jbl.api.bangla.qr.common.model.JwtErrorResponse;
import com.jbl.api.bangla.qr.custom.helper.OFSMessageGenerator;
import com.jbl.api.bangla.qr.enums.ResponseStatus;
import com.jbl.api.bangla.qr.model.dto.BanglaQrFtRes;
import com.jbl.api.bangla.qr.model.dto.BanglaQrFtReq;
import com.jbl.api.bangla.qr.tccUtility.TccUtility;

@Service
public class FtHandleService {

    private static final Logger logger = LoggerFactory.getLogger(FtHandleService.class);

    private final OFSMessageGenerator ofsMessageGenerator = new OFSMessageGenerator();

    public ResponseEntity<?> handleBanglaQrFT(BanglaQrFtReq ftReq) {
        try {
            if (ftReq.processStatus() == 3) {
                ResponseEntity<?> enquiryResult = handleEnquiry(ftReq);
                if (enquiryResult != null) {
                    return enquiryResult;
                }
                logger.info("No usable enquiry response for txRefNum :: {}, retrying FT", ftReq.txRefNum());
            }

            return handleFundsTransfer(ftReq);

        } catch (Exception e) {
            logger.error("Unexpected error while handling BanglaQr FT for txRefNum :: {}", ftReq.txRefNum(), e);
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new JwtErrorResponse(HttpStatus.OK, ResponseStatus.FIVEZ0.getValue()));
        }
    }

    private ResponseEntity<?> handleFundsTransfer(BanglaQrFtReq ftReq) throws Exception {
        String requestOfs = ofsMessageGenerator.banglaQrFTOfsGenerator(ftReq);

        TccUtility tccUtility = new TccUtility();
        String responseData = tccUtility.sendRequest(requestOfs);

        logger.info("BanglaQr FT OFS sent for txRefNum :: {}", ftReq.txRefNum());

        ResponseEntity<?> commError = handleCommError(responseData);
        if (commError != null) {
            return commError;
        }

        // TODO: parse `responseData` once the actual FUNDS.TRANSFER OFS response
        // sample/format is provided, then branch success vs business failure
        // (e.g. insufficient balance, invalid account) accordingly.

        return ResponseEntity.ok(BanglaQrFtRes.builder()
                .status(HttpStatus.OK)
                .message(ResponseStatus.TWOZ0.getText())
                .responseCode(ResponseStatus.TWOZ0.getValue())
                .ftRef(ftReq.txRefNum())
                .timestamp(new Timestamp(System.currentTimeMillis()))
                .build());
    }

    private ResponseEntity<?> handleEnquiry(BanglaQrFtReq ftReq) throws Exception {
        String requestOfs = ofsMessageGenerator.banglaQrFtEnqOfsGenerator(ftReq.txRefNum());

        TccUtility tccUtility = new TccUtility();
        String responseData = tccUtility.sendRequest(requestOfs);

        logger.info("BanglaQr FT enquiry OFS sent for txRefNum :: {}", ftReq.txRefNum());

        ResponseEntity<?> commError = handleCommError(responseData);
        if (commError != null) {
            return commError;
        }

        if (responseData == null || responseData.isBlank()) {
            return null;
        }

        // TODO: parse `responseData` once the actual enquiry OFS response
        // sample/format is provided, then return the resolved BanglaQrFtRes/
        // JwtErrorResponse, or null (no usable record) so the caller retries the FT.

        return null;
    }

    private ResponseEntity<?> handleCommError(String responseData) {
        if (responseData == null
                || responseData.equals("400")
                || responseData.equals("401")
                || responseData.equals("402")
                || responseData.equals("403")) {
            return ResponseEntity.status(HttpStatus.OK)
                    .body(new JwtErrorResponse(HttpStatus.OK, ResponseStatus.FIVEZ0.getValue()));
        }
        return null;
    }

}
