package com.jbl.api.rest.mobile.controller;

import java.sql.Timestamp;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.jbl.api.rest.mobile.common.model.JwtErrorResponse;
import com.jbl.api.rest.mobile.custom.validation.CustomValidation;
import com.jbl.api.rest.mobile.enums.MobFtStatus;
import com.jbl.api.rest.mobile.enums.ResponseStatus;
import com.jbl.api.rest.mobile.model.MobAccountMarker;
import com.jbl.api.rest.mobile.service.JwtUserService;
import com.jbl.api.rest.mobile.service.MobAccountMarkerService;
import com.jbl.api.rest.mobile.tccUtility.TccUtility;

@RestController
@CrossOrigin
@RequestMapping("/mobile/")
public class CbsAccountController {

	@Autowired
	private JwtUserService jwtUserService;

	@Autowired
	private MobAccountMarkerService mobAccountMarkerService;

	@RequestMapping(value = "/marker", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> accountMarker(@RequestBody MobAccountMarker mobAccountMarker,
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
			return errorResponsePrepare(ResponseStatus.FOURZ17.getValue(), HttpStatus.BAD_REQUEST);
		}

		String accountNo = mobAccountMarker.getAccountNo();
		String branchCode = mobAccountMarker.getBranchCode();
		String markerType = mobAccountMarker.getMarkerType();

		// Mandatory field can't be empty or null
		if (customValidation.isBlankString(accountNo) || customValidation.isBlankString(branchCode)
				|| customValidation.isBlankString(markerType)) {
			return errorResponsePrepare(ResponseStatus.FOURZ18.getValue(), HttpStatus.BAD_REQUEST);
		}

		if (!customValidation.isAccountLengthValid(accountNo)) {
			return errorResponsePrepare(ResponseStatus.FOURZ12.getValue(), HttpStatus.BAD_REQUEST);
		}

		if (!customValidation.isRequiredLength(branchCode, 4)) {
			return errorResponsePrepare(ResponseStatus.FOURZ9.getValue(), HttpStatus.BAD_REQUEST);
		}

		if (!markerType.equals("Y") && !markerType.equals("N")) {
			return errorResponsePrepare(ResponseStatus.FOURZ0.getValue(), HttpStatus.BAD_REQUEST);
		}

		mobAccountMarker.setIp(remoteAddr);
		mobAccountMarker.setHostName(host);

		String requestOFS = "JBL.MOB.ACCT.INFO,INPUT/I/PROCESS,BD001" + branchCode + "," + accountNo + ",MARKER.TYPE="
				+ markerType + ",COMPANY.CODE=BD001" + branchCode;
		System.out.println("requestOFS=" + requestOFS);

		mobAccountMarker.setOfsRequest(requestOFS);
		MobAccountMarker mobAccountMarkerSave = mobAccountMarkerService.save(mobAccountMarker);

		TccUtility tccUtility = new TccUtility();
		String responseData = tccUtility.sendRequest(requestOFS);
		mobAccountMarkerSave.setOfsResponse(responseData);

		System.out.println("responseData=" + responseData);

		ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();

		if (customValidation.isBlankString(responseData) || responseData.length() <= 0) {

			return errorResponsePrepare(ResponseStatus.FIVEZ3.getValue(), HttpStatus.OK);
		} else if (responseData.equals("400") || responseData.equals("401") || responseData.equals("402")
				|| responseData.equals("403")) {
			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.OK, ResponseStatus.FIVEZ3.getValue());
			this.updateInfo(mobAccountMarkerSave, ow.writeValueAsString(jwtErrorResponse));
			return errorResponsePrepare(ResponseStatus.FIVEZ3.getValue(), HttpStatus.OK);
		} else {

			
		}

		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(mobAccountMarker.getAccountNo());
	}

	public ResponseEntity<?> errorResponsePrepare(int value, HttpStatus httpStatus) {
		JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(httpStatus, value);
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
	}

	public void updateInfo(MobAccountMarker mobAccountMarker, String responseStr) {
		mobAccountMarker.setResponseAt(new Timestamp(System.currentTimeMillis()));
		mobAccountMarker.setHttpResponse(responseStr);
		mobAccountMarkerService.save(mobAccountMarker);
	}

}
