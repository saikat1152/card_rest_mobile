package com.jbl.api.rest.mobile.controller;

import java.sql.Timestamp;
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
import com.jbl.api.rest.mobile.common.model.AccountInfoNotFound;
import com.jbl.api.rest.mobile.common.model.JwtErrorResponse;
import com.jbl.api.rest.mobile.custom.validation.CustomValidation;
import com.jbl.api.rest.mobile.enums.ResponseStatus;
import com.jbl.api.rest.mobile.model.AccountInfoRequestMobile;
import com.jbl.api.rest.mobile.service.AccountInfoRequestMobileService;
import com.jbl.api.rest.mobile.service.JwtUserService;
import com.jbl.api.rest.mobile.tccUtility.TccUtility;

@RestController
@CrossOrigin
@RequestMapping("/mobile/")
public class CbsEnqController {

	@Autowired
	private AccountInfoRequestMobileService accountInfoRequestMobileService;

	@Autowired
	private JwtUserService jwtUserService;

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

		AccountInfoRequestMobile accountInfoRequestMobile = new AccountInfoRequestMobile();
		accountInfoRequestMobile.setJwtUserName(userName);
		accountInfoRequestMobile.setIp(remoteAddr);
		accountInfoRequestMobile.setHostName(host);
		accountInfoRequestMobile.setOfsRequest(requestOFS);
		accountInfoRequestMobile.setAccountNo(accountNo);
		accountInfoRequestMobile.setStatus(false);
		accountInfoRequestMobile.setHttpRequest(requestParams.toString());

		accountInfoRequestMobile.setRequestAt(new Timestamp(System.currentTimeMillis()));
		AccountInfoRequestMobile accountInfoRequestMobileSave = accountInfoRequestMobileService
				.save(accountInfoRequestMobile);

		String responseData = tccUtility.sendRequest(requestOFS);

		accountInfoRequestMobileSave.setOfsResponse(responseData);
		accountInfoRequestMobileSave.setResponseAt(new Timestamp(System.currentTimeMillis()));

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

		AccountInfoRequestMobile accountInfoRequestMobile = new AccountInfoRequestMobile();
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
		AccountInfoRequestMobile accountInfoRequestMobileSave = accountInfoRequestMobileService
				.save(accountInfoRequestMobile);

		String responseData = tccUtility.sendRequest(requestOFS);

		accountInfoRequestMobileSave.setOfsResponse(responseData);
		accountInfoRequestMobileSave.setResponseAt(new Timestamp(System.currentTimeMillis()));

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
					accountInfo.setBalance(Double.parseDouble(requiredData[13]));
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
		
		//int noOfTxn = requestParams.get("noOfTxn");
		//Objects.requireNonNull(noOfTxn);
		
		int noOfTxn = 15;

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
		System.out.println("responseData=" + requestOFS);

		// save log and request data into account info request table

//		AccountInfoRequestMobile accountInfoRequestMobile = new AccountInfoRequestMobile();
//		accountInfoRequestMobile.setJwtUserName(userName);
//		accountInfoRequestMobile.setIp(remoteAddr);
//		accountInfoRequestMobile.setHostName(host);
//		accountInfoRequestMobile.setOfsRequest(requestOFS);
//		accountInfoRequestMobile.setAccountNo(accountNo);
//		accountInfoRequestMobile.setStatus(false);
//		accountInfoRequestMobile.setHttpRequest(requestParams.toString());
//
//		accountInfoRequestMobile.setRequestAt(new Timestamp(System.currentTimeMillis()));
//		AccountInfoRequestMobile accountInfoRequestMobileSave = accountInfoRequestMobileService
//				.save(accountInfoRequestMobile);

		String responseData = tccUtility.sendRequest(requestOFS);
		System.out.println("responseData=" + responseData);
		
		
		
		return ResponseEntity.status(HttpStatus.OK).body("TEST");

//		accountInfoRequestMobileSave.setOfsResponse(responseData);
//		accountInfoRequestMobileSave.setResponseAt(new Timestamp(System.currentTimeMillis()));
//
//		ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
//
//		if (responseData.equals("400") || responseData.equals("401") || responseData.equals("402")
//				|| responseData.equals("403")) {
//			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.OK, ResponseStatus.FIVEZ3.getValue());
//			this.updateAccountInfo(accountInfoRequestMobileSave, ow.writeValueAsString(jwtErrorResponse));
//			return ResponseEntity.status(HttpStatus.OK).body(jwtErrorResponse);
//		} else {
//			try {
//				String spiltData = responseData.replace(",ALL.DATA::ALL.DATA,", "");
//				spiltData = spiltData.replace("\"", "");
//				String[] requiredData = spiltData.split("\\*", -1);
//				String statusCode = requiredData[0];
//
//				if (statusCode.equals("200")) {
//					AccountInfoApp accountInfo = new AccountInfoApp();
//					accountInfo.setAccountNo(requiredData[4]);
//					accountInfo.setLeagcyAccountNo(requiredData[5]);
//					accountInfo.setAccountTitle(requiredData[6]);
//					accountInfo.setCoCode(requiredData[7].replace("BD001", ""));
//					accountInfo.setCoName(requiredData[8].replace("\"", ""));
//					accountInfo.setAccountCategoryCode(requiredData[9]);
//					accountInfo.setAccountCategoryDescription(requiredData[10]);
//					accountInfo.setValid(true);
//					accountInfo.setMessage(ResponseStatus.TWOZ0.getText());
//					accountInfo.setResponseCode(ResponseStatus.TWOZ0.getValue());
//					accountInfoRequestMobileSave.setStatus(true);
//					this.updateAccountInfo(accountInfoRequestMobileSave, ow.writeValueAsString(accountInfo));
//					return ResponseEntity.status(HttpStatus.OK).body(accountInfo);
//				} else {
//					String secondStatusCode = requiredData[2];
//					AccountInfoNotFound accountInfoNotFound = null;
//					if (secondStatusCode.equals("1001")) {
//						accountInfoNotFound = new AccountInfoNotFound(ResponseStatus.FOURZ13.getText(),
//								ResponseStatus.FOURZ13.getValue(), false);
//					} else if (secondStatusCode.equals("1002")) {
//						accountInfoNotFound = new AccountInfoNotFound(ResponseStatus.FOURZ32.getText(),
//								ResponseStatus.FOURZ32.getValue(), false);
//					} else if (secondStatusCode.equals("1003")) {
//						accountInfoNotFound = new AccountInfoNotFound(ResponseStatus.FOURZ33.getText(),
//								ResponseStatus.FOURZ33.getValue(), false);
//					}
//					this.updateAccountInfo(accountInfoRequestMobileSave, ow.writeValueAsString(accountInfoNotFound));
//					return ResponseEntity.status(HttpStatus.OK).body(accountInfoNotFound);
//				}
//
//			} catch (Exception e) {
//				AccountInfoNotFound accountInfoNotFound = new AccountInfoNotFound(ResponseStatus.FIVEZ0.getText(),
//						ResponseStatus.FIVEZ0.getValue(), false);
//				this.updateAccountInfo(accountInfoRequestMobileSave, ow.writeValueAsString(accountInfoNotFound));
//				return ResponseEntity.status(HttpStatus.OK).body(accountInfoNotFound);
//			}
//		}
	}

	public void updateAccountInfo(AccountInfoRequestMobile accountInfoRequestMobileSave, String responseStr) {
		accountInfoRequestMobileSave.setResponseAt(new Timestamp(System.currentTimeMillis()));
		accountInfoRequestMobileSave.setHttpResponse(responseStr);
		accountInfoRequestMobileService.save(accountInfoRequestMobileSave);
	}

}
