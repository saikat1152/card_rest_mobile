package com.jbl.api.bangla.qr.service;

import java.sql.Timestamp;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.jbl.api.bangla.qr.common.model.FtResponseWrapper;
import com.jbl.api.bangla.qr.custom.helper.CustomHelper;
import com.jbl.api.bangla.qr.enums.CBSResponseStr;
import com.jbl.api.bangla.qr.enums.FtStatus;
import com.jbl.api.bangla.qr.enums.ResponseStatus;

/**
 * Product-agnostic CBS FT OFS response parser. Returns a plain
 * {@link FtResponseWrapper} - no ResponseEntity/HttpStatus here, so this is
 * reusable across any FT handler service, each of which maps the wrapper
 * into its own response DTO.
 */
@Service
public class FtResponseProcessor {

    private static final Logger logger = LoggerFactory.getLogger(FtResponseProcessor.class);

    private final CustomHelper customHelper = new CustomHelper();

    public FtResponseWrapper process(String responseData) {
        String[] splitData;
        String[] firstPart;
        String statusFlag;
        try {
            splitData = responseData.split(",");
            firstPart = splitData[0].split("/");
            statusFlag = firstPart.length > 2 ? firstPart[2] : "";
        } catch (Exception e) {
            // CBS returned a shape we don't parse - a business/integration condition,
            // not a code bug, so it gets its own traceable status rather than a generic 500.
            logger.error("Unparsable FT CBS response :: {}", responseData, e);
            return errorResponse(ResponseStatus.FIVEZ7, responseData);
        }

        if ("1".equals(statusFlag)) {
            return buildSuccessResponse(firstPart[0], splitData);
        }

        return buildFailureResponse(responseData);
    }

    private FtResponseWrapper buildSuccessResponse(String ftRef, String[] splitData) {
        Map<String, String> fieldMap = Arrays.stream(splitData, 1, splitData.length)
                .map(s -> s.split("=", 2))
                .filter(arr -> arr.length == 2)
                .collect(Collectors.toMap(
                        arr -> arr[0].split(":\\d+:")[0],
                        arr -> arr[1].split(":\\d+:")[0],
                        (a, b) -> a,
                        HashMap::new));

        Timestamp timestamp = null;
        String dateTimeStr = fieldMap.get("DATE.TIME");
        if (dateTimeStr != null) {
            try {
                timestamp = customHelper.parseCbsHittingTimeStamp(dateTimeStr);
            } catch (Exception e) {
                logger.warn("Unable to parse DATE.TIME field :: {}", dateTimeStr, e);
            }
        }

        return FtResponseWrapper.builder()
                .message(ResponseStatus.TWOZ0.getText())
                .responseCode(ResponseStatus.TWOZ0.getValue())
                .ftStatus(FtStatus.SUCCESS.getValue())
                .ftRef(ftRef)
                .cbsHittingTime(timestamp)
                .build();
    }

    private FtResponseWrapper buildFailureResponse(String responseData) {
        if (responseData.contains(CBSResponseStr.alreadySuccessDuplicate.getText())) {
            return FtResponseWrapper.builder()
                    .message(ResponseStatus.TWOZ2.getText())
                    .responseCode(ResponseStatus.TWOZ2.getValue())
                    .ftStatus(FtStatus.SUCCESS.getValue())
                    .ftRef(extractDuplicateFtRef(responseData))
                    .build();
        }
        if (responseData.contains(CBSResponseStr.failedDuplicate.getText())) {
            return errorResponse(ResponseStatus.TWOZ3);
        }
        if (responseData.contains(CBSResponseStr.holdOverrideBalance.getText())
                || responseData.contains(CBSResponseStr.debitAccountLessBalance.getText())) {
            return errorResponse(ResponseStatus.FOURZ14);
        }
        if (responseData.contains(CBSResponseStr.debitAccountMissing.getText())
                || responseData.contains(CBSResponseStr.customDebitAccountMissing.getText())) {
            return errorResponse(ResponseStatus.FOURZ10);
        }
        if (responseData.contains(CBSResponseStr.creditAccountMissing.getText())
                || responseData.contains(CBSResponseStr.customCreditAccountMissing.getText())) {
            return errorResponse(ResponseStatus.FOURZ7);
        }
        if (responseData.contains(CBSResponseStr.unauthorizedOverdraft.getText())) {
            return errorResponse(ResponseStatus.FOURZ38);
        }
        if (responseData.contains(CBSResponseStr.postingRestriction.getText())) {
            return errorResponse(ResponseStatus.FOURZ33);
        }
        if (responseData.contains(CBSResponseStr.valueAmountZero.getText())) {
            return errorResponse(ResponseStatus.FOURZ39);
        }
        if (responseData.contains(CBSResponseStr.invalidMinus.getText())) {
            return errorResponse(ResponseStatus.FOURZ40);
        }

        // Structurally valid response but content we don't recognize - traceable via
        // additionalInfo instead of silently reporting a generic "Transaction Failed!".
        logger.warn("Unrecognized FT CBS response, falling back to generic error :: {}", responseData);
        return errorResponse(ResponseStatus.FIVEZ7, responseData);
    }

    private FtResponseWrapper errorResponse(ResponseStatus status) {
        return FtResponseWrapper.builder()
                .message(status.getText())
                .responseCode(status.getValue())
                .ftStatus(FtStatus.FAILED.getValue())
                .build();
    }

    private FtResponseWrapper errorResponse(ResponseStatus status, String detail) {
        return FtResponseWrapper.builder()
                .message(status.getText())
                .responseCode(status.getValue())
                .ftStatus(FtStatus.FAILED.getValue())
                .additionalInfo(detail)
                .build();
    }

    // Best-effort: mirrors the RTGS reference's duplicate-success parsing.
    // Unverified against a real BanglaQr FT duplicate response sample yet.
    private String extractDuplicateFtRef(String responseData) {
        try {
            String[] parts = responseData.split(",");
            String[] secondPart = parts[1].split("-");
            return secondPart[2];
        } catch (Exception e) {
            return null;
        }
    }

}
