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
import com.jbl.api.rest.mobile.common.model.AccountMarkerResponse;
import com.jbl.api.rest.mobile.common.model.JwtErrorResponse;
import com.jbl.api.rest.mobile.custom.validation.CustomValidation;
import com.jbl.api.rest.mobile.enums.CBSResponseStr;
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

		if (customValidation.isBlankString(markerType)) {
			markerType = "Y";
		}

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

		String requestOFS = "JBL.MOB.ACCT.INFO,INPUT/I/PROCESS,BD001" + branchCode + "," + accountNo + ",MARKER.TYPE="
				+ markerType + ",COMPANY.CODE=BD001" + branchCode;

		// Check this transaction if already exist or not in database by account no

		MobAccountMarker mobAccountMarkerExist = mobAccountMarkerService.findByAccountNo(accountNo);
		if (mobAccountMarkerExist != null && mobAccountMarkerExist.isStatus()
				&& markerType.equals(mobAccountMarkerExist.getMarkerType()) && markerType.equals("Y")) {
			AccountMarkerResponse accountMarkerResponse = new AccountMarkerResponse(ResponseStatus.TWOZ0.getText(),
					ResponseStatus.TWOZ0.getValue(), accountNo, markerType);
			return ResponseEntity.status(HttpStatus.OK).body(accountMarkerResponse);
		}

		if (mobAccountMarkerExist != null) {
			mobAccountMarkerExist.setAccountNo(accountNo);
			mobAccountMarkerExist.setBranchCode(branchCode);
			mobAccountMarkerExist.setMarkerType(markerType);
			mobAccountMarkerExist.setOfsRequest(requestOFS);
			mobAccountMarkerExist.setIp(remoteAddr);
			mobAccountMarkerExist.setHostName(host);
			mobAccountMarkerExist.setRequestAt(new Timestamp(System.currentTimeMillis()));
		} else {
			mobAccountMarker.setOfsRequest(requestOFS);
			mobAccountMarker.setIp(remoteAddr);
			mobAccountMarker.setHostName(host);
			MobAccountMarker mobAccountMarkerSave = mobAccountMarkerService.save(mobAccountMarker);
			mobAccountMarkerExist = mobAccountMarkerSave;
		}

		TccUtility tccUtility = new TccUtility();
		String responseData = tccUtility.sendRequest(requestOFS);
		mobAccountMarkerExist.setOfsResponse(responseData);

		ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();

		if (responseData.equals("400") || responseData.equals("401") || responseData.equals("402")
				|| responseData.equals("403")) {
			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.OK, ResponseStatus.FIVEZ3.getValue());
			this.updateInfo(mobAccountMarkerExist, ow.writeValueAsString(jwtErrorResponse));
			return errorResponsePrepare(ResponseStatus.FIVEZ3.getValue(), HttpStatus.OK);
		} else {

			try {
				String[] spiltData = responseData.split(",");
				String[] firstPart = spiltData[0].split("/");
				String statusFlag = firstPart[2];

				if (statusFlag.equals("1") || responseData.contains(CBSResponseStr.liveRecordNotChanged.getText())) {
					if (markerType.equals("Y")) {
						mobAccountMarkerExist.setStatus(true);
					} else {
						mobAccountMarkerExist.setStatus(false);
					}
					AccountMarkerResponse accountMarkerResponse = new AccountMarkerResponse(
							ResponseStatus.TWOZ0.getText(), ResponseStatus.TWOZ0.getValue(), accountNo, markerType);
					this.updateInfo(mobAccountMarkerExist, ow.writeValueAsString(accountMarkerResponse));
					return ResponseEntity.status(HttpStatus.OK).body(accountMarkerResponse);
				} else {
					mobAccountMarkerExist.setStatus(false);
					JwtErrorResponse jwtErrorResponse = null;
					if (responseData.contains(CBSResponseStr.customAccountCoCodeInvalid.getText())) {
						jwtErrorResponse = new JwtErrorResponse(HttpStatus.OK, ResponseStatus.FOURZ11.getValue());
						this.updateInfo(mobAccountMarkerExist, ow.writeValueAsString(jwtErrorResponse));
						return errorResponsePrepare(ResponseStatus.FOURZ11.getValue(), HttpStatus.OK);
					} else {
						jwtErrorResponse = new JwtErrorResponse(HttpStatus.OK, ResponseStatus.TWOZ1.getValue());
						this.updateInfo(mobAccountMarkerExist, ow.writeValueAsString(jwtErrorResponse));
						return errorResponsePrepare(ResponseStatus.TWOZ1.getValue(), HttpStatus.OK);
					}
				}
			} catch (Exception e) {
				JwtErrorResponse jwtErrorResponse = null;
				if (responseData.contains(CBSResponseStr.cbsCredentialIssue.getText())) {
					jwtErrorResponse = new JwtErrorResponse(HttpStatus.OK, ResponseStatus.FIVEZ3.getValue());
				} else {
					jwtErrorResponse = new JwtErrorResponse(HttpStatus.OK, ResponseStatus.FIVEZ0.getValue());
				}
				this.updateInfo(mobAccountMarkerExist, ow.writeValueAsString(jwtErrorResponse));
				return ResponseEntity.status(HttpStatus.OK).body(jwtErrorResponse);
			}
		}
	}

	public ResponseEntity<?> errorResponsePrepare(int value, HttpStatus httpStatus) {
		JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(httpStatus, value);
		return ResponseEntity.status(HttpStatus.OK).body(jwtErrorResponse);
	}

	public void updateInfo(MobAccountMarker mobAccountMarker, String responseStr) {
		mobAccountMarker.setResponseAt(new Timestamp(System.currentTimeMillis()));
		mobAccountMarker.setHttpResponse(responseStr);
		mobAccountMarkerService.save(mobAccountMarker);
	}

}
