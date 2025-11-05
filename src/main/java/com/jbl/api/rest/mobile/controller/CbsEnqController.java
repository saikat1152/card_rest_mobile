package com.jbl.api.rest.mobile.controller;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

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
import com.jbl.api.rest.mobile.common.model.AccountInfoApp;
import com.jbl.api.rest.mobile.common.model.AccountInfoDetailsApp;
import com.jbl.api.rest.mobile.common.model.AccountInfoNotFound;
import com.jbl.api.rest.mobile.common.model.AccountStatementResponse;
import com.jbl.api.rest.mobile.common.model.JwtErrorResponse;
import com.jbl.api.rest.mobile.common.model.MiniStatement;
import com.jbl.api.rest.mobile.common.model.MiniStatementResponse;
import com.jbl.api.rest.mobile.common.model.TransactionReport;
import com.jbl.api.rest.mobile.common.model.TransactionReportResponse;
import com.jbl.api.rest.mobile.custom.validation.CustomValidation;
import com.jbl.api.rest.mobile.enums.CBSResponseStr;
import com.jbl.api.rest.mobile.enums.ResponseStatus;
import com.jbl.api.rest.mobile.model.MobAccountInfoRequest;
import com.jbl.api.rest.mobile.model.MobMiniStatementRequest;
import com.jbl.api.rest.mobile.model.MobRequestLog;
import com.jbl.api.rest.mobile.service.JwtUserService;
import com.jbl.api.rest.mobile.service.MobAccountInfoRequestService;
import com.jbl.api.rest.mobile.service.MobMiniStatementRequestService;
import com.jbl.api.rest.mobile.service.MobRequestLogService;
import com.jbl.api.rest.mobile.tccUtility.TccUtility;

@RestController
@CrossOrigin
@RequestMapping("/mobile/")
public class CbsEnqController {

	@Autowired
	private MobAccountInfoRequestService accountInfoRequestMobileService;

	@Autowired
	private JwtUserService jwtUserService;

	@Autowired
	private MobMiniStatementRequestService miniStatementRequestService;

	@Autowired
	private MobRequestLogService requestLogService;

	@RequestMapping(value = "/accountinfo", method = RequestMethod.GET)
	public ResponseEntity<?> getAccountInfo(@Valid @NotBlank @RequestParam Map<String, String> requestParams,
			HttpServletRequest httpServletRequest) throws Exception {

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

		String accountNo = requestParams.get("accountNo");
		Objects.requireNonNull(accountNo);

		if (customValidation.isBlankString(accountNo)) {
			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST,
					ResponseStatus.FOURZ8.getValue());
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
		}
		if (!customValidation.isAccountLengthValid(accountNo)) {
			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST,
					ResponseStatus.FOURZ12.getValue());
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
		}

		TccUtility tccUtility = new TccUtility();
		String requestOFS = "ENQUIRY.SELECT,,,E.JBL.API.APP.ACCOUNT,ACCOUNT.NUMBER:EQ=" + accountNo;

		// save log and request data into account info request table

		MobAccountInfoRequest accountInfoRequestMobile = new MobAccountInfoRequest();
		accountInfoRequestMobile.setJwtUserName(userName);
		accountInfoRequestMobile.setIp(remoteAddr);
		accountInfoRequestMobile.setHostName(host);
		accountInfoRequestMobile.setOfsRequest(requestOFS);
		accountInfoRequestMobile.setAccountNo(accountNo);
		accountInfoRequestMobile.setStatus(false);
		accountInfoRequestMobile.setHttpRequest(requestParams.toString());

		accountInfoRequestMobile.setRequestAt(new Timestamp(System.currentTimeMillis()));
		MobAccountInfoRequest accountInfoRequestMobileSave = accountInfoRequestMobileService
				.save(accountInfoRequestMobile);

		String responseData = tccUtility.sendRequest(requestOFS);
		accountInfoRequestMobileSave.setOfsResponse(responseData);

		ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();

		if (responseData.equals("400") || responseData.equals("401") || responseData.equals("402")
				|| responseData.equals("403")) {
			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.OK, ResponseStatus.FIVEZ3.getValue());
			this.updateAccountInfo(accountInfoRequestMobileSave, ow.writeValueAsString(jwtErrorResponse));
			return ResponseEntity.status(HttpStatus.OK).body(jwtErrorResponse);
		} else {
			try {
				String spiltData = responseData.replace(",ALL.DATA::ALL.DATA,", "");
				spiltData = spiltData.replace("\"", "");
				String[] requiredData = spiltData.split("\\*", -1);
				String statusCode = requiredData[0];

				if (statusCode.equals("200")) {
					AccountInfoDetailsApp accountInfo = new AccountInfoDetailsApp();
					accountInfo.setAccountNo(requiredData[4]);
					accountInfo.setLeagcyAccountNo(requiredData[5]);
					accountInfo.setAccountTitle(requiredData[6]);
					accountInfo.setCoCode(requiredData[7].replace("BD001", ""));
					accountInfo.setCoName(requiredData[8].replace("\"", ""));
					accountInfo.setAccountCategoryCode(requiredData[9]);
					accountInfo.setAccountCategoryDescription(requiredData[10]);
					accountInfo.setMobileNo(requiredData[11]);
					accountInfo.setNationalIdIdDoc(requiredData[12]);
					if (!customValidation.isBlankString(requiredData[13])) {
						accountInfo.setBalance(Double.parseDouble(requiredData[13]));
					}
					accountInfo.setFatherName(requiredData[14]);
					accountInfo.setMotherName(requiredData[15]);

					if (!customValidation.isBlankString(requiredData[16])) {
						DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyyMMdd");
						LocalDate dateOfBirth = LocalDate.parse(requiredData[16], df);
						accountInfo.setDateOfBirth(dateOfBirth);
					}

					if (!customValidation.isBlankString(requiredData[17])) {
						if (requiredData[17].equals("Y")) {
							accountInfo.setSMSAlertActive(true);
						} else {
							accountInfo.setSMSAlertActive(false);
						}
					} else {
						accountInfo.setSMSAlertActive(false);
					}

					accountInfo.setPresentAddress(requiredData[18]);
					accountInfo.setPermanenetAddress(requiredData[19]);
					accountInfo.setNationalIdAssociate(requiredData[20]);
					accountInfo.setAccountMarker(requiredData[21]);
					accountInfo.setCustomerID(requiredData[22]);
					accountInfo.setGender(requiredData[23]);
					accountInfo.setEmailAddress(requiredData[24]);

					String nationalIdDoc = requiredData[12];
					String nationalIdAssociate = requiredData[20];
					String nationalIdConverted = nationalIdDoc;

					if (customValidation.isBlankString(nationalIdConverted)) {
						nationalIdConverted = nationalIdAssociate;
					}
					nationalIdConverted = nationalIdConverted.length() > 13
							? nationalIdConverted.substring(nationalIdConverted.length() - 13)
							: nationalIdConverted;
					accountInfo.setNationalIdConvertedFromCBS(nationalIdConverted);

					accountInfo.setValid(true);
					accountInfo.setMessage(ResponseStatus.TWOZ0.getText());
					accountInfo.setResponseCode(ResponseStatus.TWOZ0.getValue());
					accountInfoRequestMobileSave.setStatus(true);
					this.updateAccountInfo(accountInfoRequestMobileSave, ow.writeValueAsString(accountInfo));
					return ResponseEntity.status(HttpStatus.OK).body(accountInfo);
				} else {
					String secondStatusCode = requiredData[2];
					AccountInfoNotFound accountInfoNotFound = null;
					if (secondStatusCode.equals("1001")) {
						accountInfoNotFound = new AccountInfoNotFound(ResponseStatus.FOURZ13.getText(),
								ResponseStatus.FOURZ13.getValue(), false);
					} else if (secondStatusCode.equals("1002")) {
						accountInfoNotFound = new AccountInfoNotFound(ResponseStatus.FOURZ32.getText(),
								ResponseStatus.FOURZ32.getValue(), false);
					} else if (secondStatusCode.equals("1003")) {
						accountInfoNotFound = new AccountInfoNotFound(ResponseStatus.FOURZ33.getText(),
								ResponseStatus.FOURZ33.getValue(), false);
					}
					this.updateAccountInfo(accountInfoRequestMobileSave, ow.writeValueAsString(accountInfoNotFound));
					return ResponseEntity.status(HttpStatus.OK).body(accountInfoNotFound);
				}

			} catch (Exception e) {
				AccountInfoNotFound accountInfoNotFound = new AccountInfoNotFound(ResponseStatus.FIVEZ0.getText(),
						ResponseStatus.FIVEZ0.getValue(), false);
				this.updateAccountInfo(accountInfoRequestMobileSave, ow.writeValueAsString(accountInfoNotFound));
				return ResponseEntity.status(HttpStatus.OK).body(accountInfoNotFound);
			}
		}
	}

	@RequestMapping(value = "/account", method = RequestMethod.GET)
	public ResponseEntity<?> accountInfoValidation(@Valid @NotBlank @RequestParam Map<String, String> requestParams,
			HttpServletRequest httpServletRequest) throws Exception {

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

		String accountNo = requestParams.get("accountNo");
		String mobile = requestParams.get("mobile");
		String nid = requestParams.get("nid");

		Objects.requireNonNull(accountNo);
		Objects.requireNonNull(mobile);
		Objects.requireNonNull(nid);

		if (customValidation.isBlankString(accountNo)) {
			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST,
					ResponseStatus.FOURZ8.getValue());
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
		}

		if (!customValidation.isAccountLengthValid(accountNo)) {
			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST,
					ResponseStatus.FOURZ12.getValue());
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
		}

		// Mandatory field can't be empty or null
		if (customValidation.isBlankString(mobile) || customValidation.isBlankString(nid)) {
			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST,
					ResponseStatus.FOURZ18.getValue());
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
		}

		TccUtility tccUtility = new TccUtility();

		String requestOFS = "ENQUIRY.SELECT,,,E.JBL.API.APP.ACCOUNT,ACCOUNT.NUMBER:EQ=" + accountNo
				+ ",ACCOUNT.MOBILE:EQ=" + mobile + ",ACCOUNT.NID:EQ=" + nid;

		// save log and request data into account info request table

		MobAccountInfoRequest accountInfoRequestMobile = new MobAccountInfoRequest();
		accountInfoRequestMobile.setJwtUserName(authentication.getName());
		accountInfoRequestMobile.setIp(remoteAddr);
		accountInfoRequestMobile.setHostName(host);
		accountInfoRequestMobile.setOfsRequest(requestOFS);
		accountInfoRequestMobile.setAccountNo(accountNo);
		accountInfoRequestMobile.setNid(nid);
		accountInfoRequestMobile.setMobile(mobile);
		accountInfoRequestMobile.setStatus(false);
		accountInfoRequestMobile.setHttpRequest(requestParams.toString());

		accountInfoRequestMobile.setRequestAt(new Timestamp(System.currentTimeMillis()));
		MobAccountInfoRequest accountInfoRequestMobileSave = accountInfoRequestMobileService
				.save(accountInfoRequestMobile);

		String responseData = tccUtility.sendRequest(requestOFS);

		accountInfoRequestMobileSave.setOfsResponse(responseData);

		ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();

		if (responseData.equals("400") || responseData.equals("401") || responseData.equals("402")
				|| responseData.equals("403")) {
			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.OK, ResponseStatus.FIVEZ3.getValue());
			this.updateAccountInfo(accountInfoRequestMobileSave, ow.writeValueAsString(jwtErrorResponse));
			return ResponseEntity.status(HttpStatus.OK).body(jwtErrorResponse);
		} else {
			try {
				String spiltData = responseData.replace(",ALL.DATA::ALL.DATA,", "");
				spiltData = spiltData.replace("\"", "");
				String[] requiredData = spiltData.split("\\*", -1);
				String statusCode = requiredData[0];

				if (statusCode.equals("200")) {
					AccountInfoApp accountInfo = new AccountInfoApp();
					accountInfo.setAccountNo(requiredData[4]);
					accountInfo.setLeagcyAccountNo(requiredData[5]);
					accountInfo.setAccountTitle(requiredData[6]);
					accountInfo.setCoCode(requiredData[7].replace("BD001", ""));
					accountInfo.setCoName(requiredData[8].replace("\"", ""));
					accountInfo.setAccountCategoryCode(requiredData[9]);
					accountInfo.setAccountCategoryDescription(requiredData[10]);

					if (!customValidation.isBlankString(requiredData[13])) {
						accountInfo.setBalance(Double.parseDouble(requiredData[13]));
					}

					if (!customValidation.isBlankString(requiredData[17])) {
						if (requiredData[17].equals("Y")) {
							accountInfo.setSMSAlertActive(true);
						} else {
							accountInfo.setSMSAlertActive(false);
						}
					} else {
						accountInfo.setSMSAlertActive(false);
					}
					accountInfo.setCustomerID(requiredData[22]);
					accountInfo.setGender(requiredData[23]);
					accountInfo.setEmailAddress(requiredData[24]);

					accountInfo.setValid(true);
					accountInfo.setMessage(ResponseStatus.TWOZ0.getText());
					accountInfo.setResponseCode(ResponseStatus.TWOZ0.getValue());
					accountInfoRequestMobileSave.setStatus(true);
					this.updateAccountInfo(accountInfoRequestMobileSave, ow.writeValueAsString(accountInfo));
					return ResponseEntity.status(HttpStatus.OK).body(accountInfo);
				} else {
					String secondStatusCode = requiredData[2];
					AccountInfoNotFound accountInfoNotFound = null;
					if (secondStatusCode.equals("1001")) {
						accountInfoNotFound = new AccountInfoNotFound(ResponseStatus.FOURZ13.getText(),
								ResponseStatus.FOURZ13.getValue(), false);
					} else if (secondStatusCode.equals("1002")) {
						accountInfoNotFound = new AccountInfoNotFound(ResponseStatus.FOURZ32.getText(),
								ResponseStatus.FOURZ32.getValue(), false);
					} else if (secondStatusCode.equals("1003")) {
						accountInfoNotFound = new AccountInfoNotFound(ResponseStatus.FOURZ33.getText(),
								ResponseStatus.FOURZ33.getValue(), false);
					} else if (secondStatusCode.equals("1004") || secondStatusCode.equals("1005")) {
						accountInfoNotFound = new AccountInfoNotFound(ResponseStatus.FOURZ21.getText(),
								ResponseStatus.FOURZ21.getValue(), false);
					}
					this.updateAccountInfo(accountInfoRequestMobileSave, ow.writeValueAsString(accountInfoNotFound));
					return ResponseEntity.status(HttpStatus.OK).body(accountInfoNotFound);
				}

			} catch (Exception e) {
				AccountInfoNotFound accountInfoNotFound = new AccountInfoNotFound(ResponseStatus.FIVEZ0.getText(),
						ResponseStatus.FIVEZ0.getValue(), false);
				this.updateAccountInfo(accountInfoRequestMobileSave, ow.writeValueAsString(accountInfoNotFound));
				return ResponseEntity.status(HttpStatus.OK).body(accountInfoNotFound);
			}
		}
	}

	@RequestMapping(value = "/accountministatement", method = RequestMethod.GET)
	public ResponseEntity<?> getAccountMiniStatement(@Valid @NotBlank @RequestParam Map<String, String> requestParams,
			HttpServletRequest httpServletRequest) throws Exception {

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

		String accountNo = requestParams.get("accountNo");
		Objects.requireNonNull(accountNo);

		// Define No Of Transaction Default Into 15
		int noOfTxn = 15;
		String noOfTxnStr = requestParams.get("noOfTxn");
		if (!customValidation.isBlankString(noOfTxnStr)) {
			noOfTxn = Integer.parseInt(noOfTxnStr);
		}

		if (customValidation.isBlankString(accountNo)) {
			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST,
					ResponseStatus.FOURZ8.getValue());
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
		}
		if (!customValidation.isAccountLengthValid(accountNo)) {
			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST,
					ResponseStatus.FOURZ12.getValue());
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
		}

		TccUtility tccUtility = new TccUtility();
		String requestOFS = "ENQUIRY.SELECT,,,E.MOB.MINI.STMT,ACCOUNT:EQ=" + accountNo + ",NO.OF.TXNS:EQ=" + noOfTxn;

		// save log and request data into account info request table

		MobMiniStatementRequest miniStatementRequest = new MobMiniStatementRequest();
		miniStatementRequest.setJwtUserName(userName);
		miniStatementRequest.setAccountNo(accountNo);
		miniStatementRequest.setNoOfTxn(noOfTxn);
		miniStatementRequest.setOfsRequest(requestOFS);
		miniStatementRequest.setIp(remoteAddr);
		miniStatementRequest.setHostName(host);
		miniStatementRequest.setHttpRequest(requestParams.toString());
		miniStatementRequest.setRequestAt(new Timestamp(System.currentTimeMillis()));

		MobMiniStatementRequest miniStatementRequestSave = miniStatementRequestService.save(miniStatementRequest);
		String responseData = tccUtility.sendRequest(requestOFS);

		miniStatementRequestSave.setOfsResponse(responseData);
		ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();

		if (responseData.equals("400") || responseData.equals("401") || responseData.equals("402")
				|| responseData.equals("403")) {
			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.OK, ResponseStatus.FIVEZ3.getValue());
			this.updateMiniStatement(miniStatementRequestSave, ow.writeValueAsString(jwtErrorResponse));
			return ResponseEntity.status(HttpStatus.OK).body(jwtErrorResponse);
		} else {
			try {

				if (responseData.contains(CBSResponseStr.enqAccountNotFound.getText())) {
					AccountInfoNotFound accountInfoNotFound = new AccountInfoNotFound(ResponseStatus.FOURZ13.getText(),
							ResponseStatus.FOURZ13.getValue(), false);
					this.updateMiniStatement(miniStatementRequestSave, ow.writeValueAsString(accountInfoNotFound));
					return ResponseEntity.status(HttpStatus.OK).body(accountInfoNotFound);

				} else {
					List<MiniStatement> miniList = new ArrayList<>();

					String responseDataTrim = responseData.substring(2);
					String[] responseAsArray = responseDataTrim.split("\",");

					for (String txnStatement : responseAsArray) {
						txnStatement = txnStatement.replace("\"", "");
						String[] txnAsArray = txnStatement.split("\\*");
						MiniStatement miniStatement = new MiniStatement();
						DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyyMMdd");
						LocalDate txnDate = LocalDate.parse(txnAsArray[0], df);
						miniStatement.setTxnDate(txnDate);
						miniStatement.setTxnType(txnAsArray[1]);
						miniStatement.setAmount(Double.parseDouble(txnAsArray[2]));
						if (txnAsArray.length > 3) {
							miniStatement.setTxnDescription(txnAsArray[3]);
						}
						if (txnAsArray.length > 4) {
							miniStatement.setTxnNarrative(txnAsArray[4]);
						}
						miniList.add(miniStatement);
					}

					miniStatementRequestSave.setNoOfTxnAvailable(miniList.size());

					MiniStatementResponse miniStatementResponse = new MiniStatementResponse();
					miniStatementResponse.setStatus(HttpStatus.OK);
					miniStatementResponse.setMessage(ResponseStatus.TWOZ0.getText());
					miniStatementResponse.setAccountNumber(accountNo);
					miniStatementResponse.setNoOfTxnAvailable(miniList.size());
					miniStatementResponse.setStatementDetails(miniList);
					miniStatementResponse.setResponseCode(ResponseStatus.TWOZ0.getValue());
					miniStatementResponse.setValid(true);

					this.updateMiniStatement(miniStatementRequestSave, ow.writeValueAsString(miniStatementResponse));
					return ResponseEntity.status(HttpStatus.OK).body(miniStatementResponse);
				}
			} catch (Exception e) {
				JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.OK,
						ResponseStatus.FIVEZ0.getValue());
				this.updateMiniStatement(miniStatementRequestSave, ow.writeValueAsString(jwtErrorResponse));
				return ResponseEntity.status(HttpStatus.OK).body(jwtErrorResponse);
			}
		}
	}

	@RequestMapping(value = "/transactionreport", method = RequestMethod.GET)
	public ResponseEntity<?> getTransactionReport(@Valid @NotBlank @RequestParam Map<String, String> requestParams,
			HttpServletRequest httpServletRequest) throws Exception {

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
		String dateFrom = requestParams.get("date");
		String dateTo = requestParams.get("dateTo");
		String transactionUniqueId = requestParams.get("transactionUniqueId");

		if (customValidation.isBlankString(dateFrom) && customValidation.isBlankString(dateTo)
				&& customValidation.isBlankString(transactionUniqueId)) {
			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST,
					ResponseStatus.FOURZ18.getValue());
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
		}

		String valueDate = !customValidation.isBlankString(dateFrom) ? dateFrom.replace("-", "") : "";
		valueDate = !customValidation.isBlankString(dateTo) ? (valueDate + " " + dateTo.replace("-", "")) : valueDate;
		valueDate = valueDate.trim();

		TccUtility tccUtility = new TccUtility();
		String requestOFS = "ENQUIRY.SELECT,,,E.JBL.API.MOB.TRN.LIST";
		requestOFS = !customValidation.isBlankString(valueDate) ? (requestOFS + ",VALUE.DATE:EQ=" + valueDate)
				: requestOFS;
		requestOFS = !customValidation.isBlankString(transactionUniqueId)
				? (requestOFS + ",UNID:EQ=" + transactionUniqueId)
				: requestOFS;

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
				TransactionReportResponse transactionReportResponse = new TransactionReportResponse();
				transactionReportResponse.setStatus(HttpStatus.OK);
				transactionReportResponse.setResponseCode(ResponseStatus.TWOZ0.getValue());
				transactionReportResponse.setMessage(ResponseStatus.TWOZ0.getText());

				if (responseData.contains(CBSResponseStr.enqAccountNotFound.getText())) {
					this.updateRequestLog(requestLogSave, ow.writeValueAsString(transactionReportResponse));
					return ResponseEntity.status(HttpStatus.OK).body(transactionReportResponse);
				} else {
					List<TransactionReport> txnList = new ArrayList<>();
					DateTimeFormatter df = new DateTimeFormatterBuilder().parseCaseInsensitive()
							.appendPattern("dd MMM yyyy").toFormatter();

					String responseDataTrim = responseData.substring(responseData.indexOf("Narrative::Narrative,") + 21,
							responseData.length());
					String[] responseAsArray = responseDataTrim.split(",");
					for (String txnStatement : responseAsArray) {
						txnStatement = txnStatement.substring(1);
						txnStatement = txnStatement.replaceAll("\\s+", " ");
						String[] txnAsArray = txnStatement.split("\" \"");

						TransactionReport transactionReport = new TransactionReport();
						transactionReport.setTransactionUniqueId(txnAsArray[0].trim());
						LocalDate txnDate = LocalDate.parse(txnAsArray[1].trim(), df);
						transactionReport.setTxnDate(txnDate);
						transactionReport.setFtRef(txnAsArray[2].trim());
						transactionReport.setDebitAccNo(txnAsArray[3].trim());
						transactionReport.setCreditAccNo(txnAsArray[4].trim());
						transactionReport.setCreditAccName(txnAsArray[5].trim());
						transactionReport.setDebitBranchCode(txnAsArray[6].trim());
						transactionReport.setCreditBranchCode(txnAsArray[7].trim());
						transactionReport.setAmount(Double.parseDouble(txnAsArray[8].trim()));
						transactionReport.setTxnNarrative((txnAsArray[10].replace("\"", "")).trim());
						txnList.add(transactionReport);
					}
					transactionReportResponse.setStatementDetails(txnList);
					transactionReportResponse.setNoOfTxnAvailable(txnList.size());
					this.updateRequestLog(requestLogSave, ow.writeValueAsString(transactionReportResponse));
					return ResponseEntity.status(HttpStatus.OK).body(transactionReportResponse);
				}

			} catch (Exception e) {
				JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.OK,
						ResponseStatus.FIVEZ0.getValue());
				this.updateRequestLog(requestLogSave, ow.writeValueAsString(jwtErrorResponse));
				return ResponseEntity.status(HttpStatus.OK).body(jwtErrorResponse);
			}
		}
	}

	@RequestMapping(value = "/accountstatement", method = RequestMethod.GET)
	public ResponseEntity<?> getAccountStatement(@Valid @NotBlank @RequestParam Map<String, String> requestParams,
			HttpServletRequest httpServletRequest) throws Exception {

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
		String dateFrom = requestParams.get("dateFrom");
		String dateTo = requestParams.get("dateTo");
		String accountNo = requestParams.get("accountNo");

		if (customValidation.isBlankString(dateFrom) && customValidation.isBlankString(dateTo)
				&& customValidation.isBlankString(accountNo)) {
			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST,
					ResponseStatus.FOURZ18.getValue());
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
		}

		String bookingDate = !customValidation.isBlankString(dateFrom) ? dateFrom.replace("-", "") : "";
		bookingDate = !customValidation.isBlankString(dateTo) ? (bookingDate + " " + dateTo.replace("-", ""))
				: bookingDate;
		bookingDate = bookingDate.trim();

		TccUtility tccUtility = new TccUtility();
		String requestOFS = "ENQUIRY.SELECT,,,JBL.AC.STMT.COMB.NEW";
		requestOFS = !customValidation.isBlankString(bookingDate) ? (requestOFS + ",BOOKING.DATE:RG=" + bookingDate)
				: requestOFS;
		requestOFS = !customValidation.isBlankString(accountNo) ? (requestOFS + ",ACCOUNT:EQ=" + accountNo)
				: requestOFS;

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
				AccountStatementResponse accountStatementResponse = new AccountStatementResponse();
				accountStatementResponse.setStatus(HttpStatus.OK);
				accountStatementResponse.setResponseCode(ResponseStatus.TWOZ0.getValue());
				accountStatementResponse.setMessage(ResponseStatus.TWOZ0.getText());
				accountStatementResponse.setStatementData(responseData);
				this.updateRequestLog(requestLogSave, ow.writeValueAsString(accountStatementResponse));
				return ResponseEntity.status(HttpStatus.OK).body(accountStatementResponse);
			} catch (Exception e) {
				JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.OK,
						ResponseStatus.FIVEZ0.getValue());
				this.updateRequestLog(requestLogSave, ow.writeValueAsString(jwtErrorResponse));
				return ResponseEntity.status(HttpStatus.OK).body(jwtErrorResponse);
			}
		}
	}

	public void updateAccountInfo(MobAccountInfoRequest accountInfoRequestMobileSave, String responseStr) {
		accountInfoRequestMobileSave.setResponseAt(new Timestamp(System.currentTimeMillis()));
		accountInfoRequestMobileSave.setHttpResponse(responseStr);
		accountInfoRequestMobileService.save(accountInfoRequestMobileSave);
	}

	public void updateMiniStatement(MobMiniStatementRequest miniStatementRequest, String responseStr) {
		miniStatementRequest.setResponseAt(new Timestamp(System.currentTimeMillis()));
		miniStatementRequest.setHttpResponse(responseStr);
		miniStatementRequestService.save(miniStatementRequest);
	}

	public void updateRequestLog(MobRequestLog requestLog, String responseStr) {
		requestLog.setResponseAt(new Timestamp(System.currentTimeMillis()));
		requestLog.setHttpResponse(responseStr);
		requestLogService.save(requestLog);
	}

}
