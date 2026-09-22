package com.jbl.api.bangla.qr.service;

import org.apache.catalina.mapper.Mapper;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.jbl.api.bangla.qr.common.model.FtResponseWrapper;
import com.jbl.api.bangla.qr.common.model.JwtErrorResponse;
import com.jbl.api.bangla.qr.constants.BanglaQrAccountConstants;
import com.jbl.api.bangla.qr.constants.JwtErrorsCBS;
import com.jbl.api.bangla.qr.constants.TransactionTypes;
import com.jbl.api.bangla.qr.custom.helper.OFSMessageGenerator;
import com.jbl.api.bangla.qr.model.dto.BanglaQrFtReq;
import com.jbl.api.bangla.qr.model.dto.BanglaQrFtRes;
import com.jbl.api.bangla.qr.tccUtility.TccUtility;

@Service
public class FtHandleService {

    private static final Logger logger = LoggerFactory.getLogger(FtHandleService.class);
    private static final Logger ftLogger = LoggerFactory.getLogger("ft_query");

    private final OFSMessageGenerator ofsMessageGenerator = new OFSMessageGenerator();

    @Autowired
    private TccUtility tccUtility;

    @Autowired
    private FtResponseProcessor ftResponseProcessor;

    public ResponseEntity<?> handleBanglaQrFT(BanglaQrFtReq ftReq) throws Exception {
        if (ftReq.processStatus() == 3) {
            ResponseEntity<?> enquiryResult = handleEnquiry(ftReq);
            if (enquiryResult != null) {
                return enquiryResult;
            }
            logger.info("No usable enquiry response for txRefNum :: {}, retrying FT", ftReq.txRefNum());
        }

        return handleFundsTransfer(ftReq);
    }

    private ResponseEntity<?> handleFundsTransfer(BanglaQrFtReq ftReq) throws Exception {

        String requestOfs = ofsMessageGenerator.banglaQrFTOfsGenerator(ftReq);

        String responseData = tccUtility.sendRequest(requestOfs);
        

        logger.info("BanglaQr FT Response Data :: {}", responseData);

        ResponseEntity<?> commError = handleCommError(responseData);
        if (commError != null) {
            return commError;
        }

        FtResponseWrapper wrapper = ftResponseProcessor.process(responseData);
        return ResponseEntity.ok(toBanglaQrFtRes(ftReq, wrapper, requestOfs, responseData));
    }

    private ResponseEntity<?> handleEnquiry(BanglaQrFtReq ftReq) throws Exception {
        String requestOfs = ofsMessageGenerator.banglaQrFtEnqOfsGenerator(ftReq.txRefNum());

        String responseData = tccUtility.sendRequest(requestOfs);
        

        logger.info("BanglaQr FT enquiry OFS sent for txRefNum :: {}", ftReq.txRefNum());

        ResponseEntity<?> commError = handleCommError(responseData);
        if (commError != null) {
            return commError;
        }

        if (responseData == null || responseData.isBlank()) {
            return null;
        }

        FtResponseWrapper wrapper = ftResponseProcessor.processEnquiry(responseData);
        if (wrapper == null) {
            return null;
        }
        return ResponseEntity.ok(toBanglaQrFtRes(ftReq, wrapper, requestOfs, responseData));
    }

    private BanglaQrFtRes toBanglaQrFtRes(BanglaQrFtReq ftReq, FtResponseWrapper wrapper, String requestOfs, String responseData) {
        JSONObject ftLog = new JSONObject();
        ftLog.put("uniqueId", ftReq.txRefNum());
        ftLog.put("timestamp", wrapper.getCbsHittingTime());
        ftLog.put("ftRef", wrapper.getFtRef());
        ftLog.put("amount", ftReq.amount());
        ftLog.put("debitAccountNo", "ON-US".equals(ftReq.qrTxType())
                ? BanglaQrAccountConstants.ON_US : BanglaQrAccountConstants.OFF_US);
        ftLog.put("creditAccountNo", ftReq.creditAccountNo());
        ftLog.put("transactionType", TransactionTypes.ACCI);
        ftLog.put("ofsRequest", requestOfs);
        ftLog.put("ofsResponse", responseData);
        ftLogger.info(ftLog.toString());

        return BanglaQrFtRes.builder()
                .status(HttpStatus.OK)
                .message(wrapper.getMessage())
                .responseCode(wrapper.getResponseCode())
                .ftRef(wrapper.getFtRef())
                .uniqueEft(ftReq.txRefNum())
                .additionalInfo(wrapper.getAdditionalInfo()!=null?wrapper.getAdditionalInfo():ftReq.fiName()+"-"+ftReq.fiName()+"-"+ftReq.rrnCode()+"- CR")
                .timestamp(wrapper.getCbsHittingTime())
                .ofsRequest(requestOfs)
                .ofsResponse(responseData)
                .txType(TransactionTypes.ACCI)
                .debitAccNo("ON-US".equals(ftReq.qrTxType())
                ? BanglaQrAccountConstants.ON_US : BanglaQrAccountConstants.OFF_US)
                .build();
    }

    private ResponseEntity<?> handleCommError(String responseData) {
        // if (responseData == null
        // || responseData.equals("400")
        // || responseData.equals("401")
        // || responseData.equals("402")
        // || responseData.equals("403")) {
        // return ResponseEntity.status(HttpStatus.OK)
        // .body(new JwtErrorResponse(HttpStatus.OK, ResponseStatus.FIVEZ0.getValue()));
        // }

        if (responseData.startsWith("40")
                || responseData.equals("499")) {

            JwtErrorResponse jwtErrorResponse = JwtErrorsCBS.getCbsJwtError(responseData);
            // logger.error("CBS rechecking failed for RTGS with FAILED Status ID :: {}", uniqueId);
            // ftExist.setStatus(FtStatus.FAILED.getValue());
            // ftExist.setFtResponseStr(Mapper.mapToJsonString(jwtErrorResponse));
            // ftExist.setOfsResponse(uniqueIdTransactioncheck);

            // ftExist.setIssueDate(ftInfo.getIssueDate());

            // service.save(ftExist);

            // logger.error("Jboss Server Error with ID :: {} :: \n error :: {}", uniqueId, jwtErrorResponse);

            return ResponseEntity.status(HttpStatus.OK).body(jwtErrorResponse);

        }

        return null;
    }

}
