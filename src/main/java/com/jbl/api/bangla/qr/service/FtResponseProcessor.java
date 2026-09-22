package com.jbl.api.bangla.qr.service;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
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

    private static final Pattern QUOTED_VALUE = Pattern.compile("\"([^\"]*)\"");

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
            return errorResponse(ResponseStatus.FOURZ41, responseData);
        }

        if ("1".equals(statusFlag)) {
            return buildSuccessResponse(firstPart[0], splitData);
        }

        return buildFailureResponse(responseData);
    }

    /**
     * Enquiry response has a completely different shape from the FT-submission
     * response handled by {@link #process(String)}: "" ,&lt;"/"-separated
     * CBS_FIELD::Label header&gt;,&lt;TAB-separated, quoted data row&gt;. A non-blank
     * result here means CBS found an existing record for this unique ID, i.e. the
     * FT already completed successfully under it.
     */
    public FtResponseWrapper processEnquiry(String responseData) {
        if (responseData.contains(CBSResponseStr.enqAccountNotFound.getText())) {
            // CBS explicitly has no record under this unique ID - not a parse failure,
            // signal the caller to fall through and submit the actual FT.
            logger.info("FT enquiry found no CBS record, will retry FT submission :: {}", responseData);
            return null;
        }
        try {
            String[] splitData = responseData.split(",", 3);
            String[] headerFields = splitData[1].split("/");

            List<String> dataValues = new ArrayList<>();
            Matcher matcher = QUOTED_VALUE.matcher(splitData[2]);
            while (matcher.find()) {
                dataValues.add(matcher.group(1).trim());
            }

            Map<String, String> fieldMap = new HashMap<>();
            for (int i = 0; i < headerFields.length && i < dataValues.size(); i++) {
                String key = headerFields[i].split("::")[0];
                fieldMap.put(key, dataValues.get(i));
            }

            return buildEnquiryFoundResponse(fieldMap);
        } catch (Exception e) {
            logger.error("Unparsable FT enquiry CBS response :: {}", responseData, e);
            return errorResponse(ResponseStatus.FOURZ41, responseData);
        }
    }

    private FtResponseWrapper buildEnquiryFoundResponse(Map<String, String> fieldMap) {
        Timestamp cbsHittingTime = null;
        String dateTimeStr = fieldMap.get("Date Time");
        if (dateTimeStr != null) {
            try {
                cbsHittingTime = customHelper.parseCbsHittingTimeStamp(dateTimeStr);
            } catch (Exception e) {
                logger.warn("Unable to parse enquiry Date Time field :: {}", dateTimeStr, e);
            }
        }

        return FtResponseWrapper.builder()
                .message(ResponseStatus.TWOZ2.getText())
                .responseCode(ResponseStatus.TWOZ2.getValue())
                .ftStatus(FtStatus.SUCCESS.getValue())
                .ftRef(fieldMap.get("TRANS.REF"))
                .uniqueOperationTransactionId(fieldMap.get("@ID"))
                .cbsHittingTime(cbsHittingTime)
                .additionalInfo(fieldMap.get("Narrative"))
                .build();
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
        return errorResponse(ResponseStatus.FOURZ42, responseData);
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
