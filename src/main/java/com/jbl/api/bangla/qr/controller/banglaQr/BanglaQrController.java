package com.jbl.api.bangla.qr.controller.banglaQr;


import org.springframework.web.bind.annotation.RestController;
import java.util.Objects;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.jbl.api.bangla.qr.common.model.AccountInfoNotFound;

import com.jbl.api.bangla.qr.common.model.CardInfoNotFound;
import com.jbl.api.bangla.qr.common.model.CustomerDetailsBanglaQr;
import com.jbl.api.bangla.qr.common.model.JwtErrorResponse;
import com.jbl.api.bangla.qr.custom.validation.CustomValidation;
import com.jbl.api.bangla.qr.enums.ResponseStatus;
import com.jbl.api.bangla.qr.model.AccountInfoBanglaQR;
import com.jbl.api.bangla.qr.model.dto.BanglaQrFtReq;
import com.jbl.api.bangla.qr.service.FtHandleService;
import com.jbl.api.bangla.qr.service.JwtUserService;
import com.jbl.api.bangla.qr.service.QrCodeCustomerInfoService;

import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import com.fasterxml.jackson.databind.ObjectWriter;

@RestController
@CrossOrigin
@RequestMapping("/banglaqr/")
public class BanglaQrController {

	@Autowired
	private JwtUserService jwtUserService;

	@Autowired
	private QrCodeCustomerInfoService qrCodeCustomerInfoService;

	@Autowired
	private FtHandleService ftHandleService;

    private static final org.slf4j.Logger accountLogger = org.slf4j.LoggerFactory.getLogger("account_query");

	private record IpCheckResult(String host, String remoteAddr, String userName, ResponseEntity<?> error) {
	}

	private IpCheckResult validateRequestIp(HttpServletRequest httpServletRequest) {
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
					ResponseStatus.FOURZ17.getText(), ResponseStatus.FOURZ17.getValue());
			return new IpCheckResult(host, remoteAddr, userName,
					ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse));
		}
		return new IpCheckResult(host, remoteAddr, userName, null);
	}

        @RequestMapping(value = "/account", method = RequestMethod.GET)
	public ResponseEntity<?> cardInfoValidationDetails(@RequestParam Map<String, String> requestParams,
			HttpServletRequest httpServletRequest) throws Exception {

		IpCheckResult ipCheckResult = validateRequestIp(httpServletRequest);
		if (ipCheckResult.error() != null) {
			return ipCheckResult.error();
		}
		String host = ipCheckResult.host();
		String remoteAddr = ipCheckResult.remoteAddr();
		String userName = ipCheckResult.userName();

		CustomValidation customValidation = new CustomValidation();

		String accountNo = requestParams.get("accountNo");

		Objects.requireNonNull(accountNo);
		
		if (customValidation.isBlankString(accountNo)) {
			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST,
					ResponseStatus.FOURZ8.getText(), ResponseStatus.FOURZ8.getValue());
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
		}

		if (!customValidation.isAccountLengthValid(accountNo)) {
			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST,
					ResponseStatus.FOURZ12.getText(), ResponseStatus.FOURZ12.getValue());
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
		}

		// Log the request via DB-friendly logger
		org.json.JSONObject logObject = new org.json.JSONObject();
		logObject.put("username", userName);
		logObject.put("accountNo", accountNo);
		logObject.put("remote_ip", remoteAddr);
		logObject.put("host", host);
		accountLogger.info(logObject.toString());

		return qrCodeCustomerInfoService.getCardInfoValidationDetails(accountNo);
    }

	@RequestMapping(value = "/ft", method = RequestMethod.POST)
	public ResponseEntity<?> fundTransfer(@RequestBody BanglaQrFtReq banglaQrFtReq, HttpServletRequest httpServletRequest) throws Exception {

		IpCheckResult ipCheckResult = validateRequestIp(httpServletRequest);
		if (ipCheckResult.error() != null) {
			return ipCheckResult.error();
		}
		String host = ipCheckResult.host();
		String remoteAddr = ipCheckResult.remoteAddr();
		String userName = ipCheckResult.userName();

		// TODO: logging to be added separately

		return ftHandleService.handleBanglaQrFT(banglaQrFtReq);
	}

}
