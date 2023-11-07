package com.jbl.api.rest.mobile.controller;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
//import com.jbl.api.rest.bkash.common.model.BkashVendorTransactionNotFoundResponse;
//import com.jbl.api.rest.bkash.common.model.BkashVendorTransactionVerifyResponse;
//import com.jbl.api.rest.bkash.model.BkashVendorTransactionVerify;
import com.jbl.api.rest.mobile.common.model.AccountInfoNotFound;
import com.jbl.api.rest.mobile.common.model.JwtErrorResponse;
import com.jbl.api.rest.mobile.common.model.SanchaypatraTxnVerify;
import com.jbl.api.rest.mobile.custom.validation.CustomValidation;
import com.jbl.api.rest.mobile.enums.CBSResponseStr;
import com.jbl.api.rest.mobile.enums.ResponseStatus;
import com.jbl.api.rest.mobile.model.MobRequestLog;
import com.jbl.api.rest.mobile.tccUtility.TccUtility;
import com.jbl.api.rest.mobile.service.JwtUserService;
import com.jbl.api.rest.mobile.service.MobRequestLogService;

@RestController
@CrossOrigin
@RequestMapping("/sanchaypatra/")
public class SanchaypatraController {
	@Autowired
	private MobRequestLogService requestLogService;

	@Autowired
	private JwtUserService jwtUserService;

	@RequestMapping(value = "/transaction-verify", method = RequestMethod.GET)
	public ResponseEntity<?> getTransactionReport(@Valid @NotBlank @RequestParam Map<String, String> requestParams,
			HttpServletRequest httpServletRequest) throws Exception {

		String cbsTxn = requestParams.get("cbs_txn").toUpperCase();

		if (!cbsTxn.startsWith("FT")) {
			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST,
					ResponseStatus.FOURZ34.getValue());
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
		}

		CustomValidation customValidation = new CustomValidation();

		// Check request IP and validate this IP in accept list
		String host = httpServletRequest.getRemoteHost();
		String remoteAddr = httpServletRequest.getHeader("X-FORWARDED-FOR");
		if (remoteAddr == null) {
			remoteAddr = httpServletRequest.getRemoteAddr();
		}
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		String userName = authentication.getName();
		boolean status = customValidation.checkRequestIP(jwtUserService, userName, remoteAddr);
		if (!status) {
			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST,
					ResponseStatus.FOURZ17.getValue());
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
		}

		String requestUri = httpServletRequest.getRequestURI();

		TccUtility tccUtility = new TccUtility();

		String requestOFS = "ENQUIRY.SELECT,,,E.JBL.SANCHAYPATRA.TRN.VAL,TRN.REF:EQ=" + cbsTxn;

		// save log and request data into request log table
		MobRequestLog requestLog = new MobRequestLog();
		requestLog.setJwtUserName(userName);
		requestLog.setOfsRequest(requestOFS);
		requestLog.setIp(remoteAddr);
		requestLog.setHostName(host);
		requestLog.setHttpRequest(requestParams.toString());
		requestLog.setRequestUri(requestUri);

		MobRequestLog requestLogSave = requestLogService.save(requestLog);
		String responseData = tccUtility.sendRequest(requestOFS);

		ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();

		if (responseData.equals("400") || responseData.equals("401") || responseData.equals("402")
				|| responseData.equals("403")) {
			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.OK, ResponseStatus.FIVEZ3.getValue());
			this.updateRequestLog(requestLogSave, ow.writeValueAsString(jwtErrorResponse));
			return ResponseEntity.status(HttpStatus.OK).body(jwtErrorResponse);
		} else {
			try {
//				SanchaypatraTxnVerifyResponse sanchaypatraTxnVerifyResponse = new SanchaypatraTxnVerifyResponse();
//				sanchaypatraTxnVerifyResponse.setStatus(HttpStatus.OK);
//				sanchaypatraTxnVerifyResponse.setResponseCode(ResponseStatus.TWOZ0.getValue());
//				sanchaypatraTxnVerifyResponse.setMessage(ResponseStatus.TWOZ0.getText());

				SanchaypatraTxnVerify sanchaypatraTxnVerify = new SanchaypatraTxnVerify();
//				sanchaypatraTxnVerify.setStatus(HttpStatus.OK);

				if (responseData.contains(CBSResponseStr.enqAccountNotFound.getText())) {
					this.updateRequestLog(requestLogSave, ow.writeValueAsString(sanchaypatraTxnVerify));
					return ResponseEntity.status(HttpStatus.OK).body(sanchaypatraTxnVerify);
				} else {

					DateTimeFormatter df = new DateTimeFormatterBuilder().parseCaseInsensitive()
							.appendPattern("yyyyMMdd").toFormatter();

					String responseDataTrim = responseData.substring(responseData.indexOf(",DATA::DATA,") + 13,
							responseData.length() - 1);

					String txnStatement = responseDataTrim.replaceAll("\\s+", " ");
					String[] txnAsArray = txnStatement.split("\\*");

//					System.out.println("Server Response#" + responseDataTrim);

					int responseCode = Integer.parseInt(txnAsArray[0]);
					if (responseCode == 200) {
						if (!customValidation.isBlankString(txnAsArray[1])) {
							sanchaypatraTxnVerify.setAmount(Double.parseDouble(txnAsArray[1]));
						}

						LocalDate transactionDate = LocalDate.parse(txnAsArray[2].trim(), df);
						sanchaypatraTxnVerify.setTransactionDate(transactionDate);

						sanchaypatraTxnVerify.setDebitAccount(txnAsArray[3].trim());
						sanchaypatraTxnVerify.setChequeNo(txnAsArray[4].trim());
						sanchaypatraTxnVerify.setDebitBrCode(txnAsArray[5].trim());
						sanchaypatraTxnVerify.setDebitAccountTitle(txnAsArray[6].trim());
						sanchaypatraTxnVerify.setDebitAccountMobile(txnAsArray[7].trim());
						sanchaypatraTxnVerify.setCreditAccount(txnAsArray[8].trim());
						sanchaypatraTxnVerify.setCreditBrCode(txnAsArray[9].trim());
						sanchaypatraTxnVerify.setCreditAccountTitle(txnAsArray[10].trim());

						sanchaypatraTxnVerify.setResponseCode(responseCode);
						sanchaypatraTxnVerify.setMessage("Data Verified Successfully");
						sanchaypatraTxnVerify.setValid(true);
						this.updateRequestLog(requestLogSave, ow.writeValueAsString(sanchaypatraTxnVerify));
						return ResponseEntity.status(HttpStatus.OK).body(sanchaypatraTxnVerify);

					} else if (responseCode == 201) {
						AccountInfoNotFound accountInfoNotFound = new AccountInfoNotFound("Invalid Input Provided",
								responseCode, false);
						this.updateRequestLog(requestLogSave, ow.writeValueAsString(accountInfoNotFound));
						return ResponseEntity.status(HttpStatus.OK).body(accountInfoNotFound);
					} else {
						AccountInfoNotFound accountInfoNotFound = new AccountInfoNotFound(
								"Something wrong! Please try again", responseCode, false);
						this.updateRequestLog(requestLogSave, ow.writeValueAsString(accountInfoNotFound));
						return ResponseEntity.status(HttpStatus.OK).body(accountInfoNotFound);
					}

				}

			} catch (Exception e) {
				System.out.println("Exception ## " + e.toString());
				JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.OK,
						ResponseStatus.FIVEZ0.getValue());
				this.updateRequestLog(requestLogSave, ow.writeValueAsString(jwtErrorResponse));
				return ResponseEntity.status(HttpStatus.OK).body(jwtErrorResponse);
			}
		}
	}

	public void updateRequestLog(MobRequestLog requestLog, String responseStr) {
		requestLog.setResponseAt(new Timestamp(System.currentTimeMillis()));
		requestLog.setHttpResponse(responseStr);
		requestLogService.save(requestLog);
	}

}
