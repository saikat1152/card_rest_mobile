package com.jbl.api.bangla.qr.controller;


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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import com.fasterxml.jackson.databind.ObjectWriter;

@RestController
@CrossOrigin
@RequestMapping("/banglaqr/")
public class QrCodeCustomerInfoController {

	@Autowired
	private JwtUserService jwtUserService;

	@Autowired
	private QrCodeCustomerInfoService qrCodeCustomerInfoService;

    private static final org.slf4j.Logger accountLogger = org.slf4j.LoggerFactory.getLogger("account_query");


        @RequestMapping(value = "/account", method = RequestMethod.GET)
	public ResponseEntity<?> cardInfoValidationDetails(@RequestParam Map<String, String> requestParams,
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

		// Log the request via DB-friendly logger
		org.json.JSONObject logObject = new org.json.JSONObject();
		logObject.put("username", userName);
		logObject.put("accountNo", accountNo);
		logObject.put("remote_ip", remoteAddr);
		logObject.put("host", host);
		accountLogger.info(logObject.toString());

		return qrCodeCustomerInfoService.getCardInfoValidationDetails(accountNo);
    }

}
