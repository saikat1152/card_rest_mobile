package com.jbl.t24.rest.api.controller;

import java.sql.Timestamp;
import java.util.Map;
import java.util.Objects;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;

import org.json.JSONObject;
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
import com.jbl.t24.rest.api.common.model.AccountInfoApp;
import com.jbl.t24.rest.api.common.model.AccountInfoNotFound;
import com.jbl.t24.rest.api.common.model.JwtErrorResponse;
import com.jbl.t24.rest.api.custom.validation.CustomValidation;
import com.jbl.t24.rest.api.enums.ResponseStatus;
import com.jbl.t24.rest.api.model.AccountInfoRequestMobile;
import com.jbl.t24.rest.api.service.AccountInfoRequestMobileService;
import com.jbl.t24.rest.api.tccUtility.TccUtility;

@RestController
@CrossOrigin
@RequestMapping("/mobile/")
public class CbsEnqController {

	@Autowired
	private AccountInfoRequestMobileService accountInfoRequestMobileService;

	@RequestMapping(value = "/account", method = RequestMethod.GET)
	public ResponseEntity<?> accountInfo(@Valid @NotBlank @RequestParam Map<String, String> requestParams,
			HttpServletRequest httpServletRequest) throws Exception {

		String accountNo = requestParams.get("accountNo");
		String mobile = requestParams.get("mobile");
		String nid = requestParams.get("nid");

		Objects.requireNonNull(accountNo);
		Objects.requireNonNull(mobile);
		Objects.requireNonNull(nid);

		CustomValidation customValidation = new CustomValidation();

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

		// Mandatory field can't be empty or null
		if (customValidation.isBlankString(mobile) || customValidation.isBlankString(nid)) {
			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST,
					ResponseStatus.FOURZ18.getText(), ResponseStatus.FOURZ18.getValue());
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
		}

		TccUtility tccUtility = new TccUtility();

		String requestOFS = "ENQUIRY.SELECT,,,E.JBL.API.APP.ACCOUNT,ACCOUNT.NUMBER:EQ=" + accountNo;

		// save log and request data into account info request table

		AccountInfoRequestMobile accountInfoRequestMobile = new AccountInfoRequestMobile();
		String remoteAddr = httpServletRequest.getHeader("X-FORWARDED-FOR");
		if (remoteAddr == null) {
			remoteAddr = httpServletRequest.getRemoteAddr();
		}
		String host = httpServletRequest.getRemoteHost();
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		accountInfoRequestMobile.setJwtUserName(authentication.getName());
		accountInfoRequestMobile.setIp(remoteAddr);
		accountInfoRequestMobile.setHostName(host);
		accountInfoRequestMobile.setOfsRequest(requestOFS);
		accountInfoRequestMobile.setAccountNo(accountNo);

		JSONObject jsonObject = new JSONObject();
		jsonObject.put("mobile", mobile);
		jsonObject.put("nid", nid);
		accountInfoRequestMobile.setHttpRequest(jsonObject.toString());

		accountInfoRequestMobile.setRequestAt(new Timestamp(System.currentTimeMillis()));
		AccountInfoRequestMobile accountInfoRequestMobileSave = accountInfoRequestMobileService
				.save(accountInfoRequestMobile);

		System.out.println("requestOFS " + requestOFS);
		String responseData = tccUtility.sendRequest(requestOFS);
		System.out.println("responseData " + responseData);

		accountInfoRequestMobileSave.setOfsResponse(responseData);
		accountInfoRequestMobileSave.setResponseAt(new Timestamp(System.currentTimeMillis()));

		ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();

		if (responseData.equals("400") || responseData.equals("401") || responseData.equals("402")
				|| responseData.equals("403")) {
			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.OK, ResponseStatus.FIVEZ3.getText(),
					ResponseStatus.FIVEZ3.getValue());
			this.updateAccountInfo(accountInfoRequestMobileSave, ow.writeValueAsString(jwtErrorResponse));
			return ResponseEntity.status(HttpStatus.OK).body(jwtErrorResponse);
		} else {
			try {
				String spiltData = responseData.replace(",ALL.DATA::ALL.DATA,", "");
				spiltData = spiltData.replace("\"", "");
				String[] secondPart = spiltData.split("\\*", -1);

				String message = secondPart[0];
				String statusCode = secondPart[1];
				if (statusCode.equals("200")) {
					String flagValue = secondPart[2];
					if (flagValue.equals("1")) {

						String accMobile = secondPart[6];
						String accLegalId = secondPart[7];
						String accLegalDoc = secondPart[12];

						// fin the NID from string if they exist
						String sNID = "";

						if (!customValidation.isBlankString(accLegalId)) {
							String[] dbLegalDocNameSplit = accLegalDoc.split("\n");
							String[] dbLegalIdSplit = accLegalId.split("\n");
							String searchNID = "NATIONAL.ID";
							int index = 0;
							for (String s : dbLegalDocNameSplit) {
								if (s.equals(searchNID)) {
									sNID = dbLegalIdSplit[index];
								}
								index++;
							}
						}

						if (accMobile.equals(mobile) && sNID.equals(nid)) {
							AccountInfoApp accountInfo = new AccountInfoApp();
							accountInfo.setAccountNo(secondPart[3]);
							accountInfo.setLeagcyAccountNo(secondPart[4]);
							accountInfo.setAccountTitle(secondPart[5]);
							accountInfo.setCoCode(secondPart[8].replace("BD001", ""));
							accountInfo.setCoName(secondPart[9].replace("\"", ""));
							accountInfo.setBalance(Double.parseDouble(secondPart[10]));
							accountInfo.setValid(true);
							accountInfo.setMessage(ResponseStatus.TWOZ0.getText());
							accountInfo.setResponseCode(ResponseStatus.TWOZ0.getValue());
							this.updateAccountInfo(accountInfoRequestMobileSave, ow.writeValueAsString(accountInfo));
							return ResponseEntity.status(HttpStatus.OK).body(accountInfo);
						} else {
							AccountInfoNotFound accountInfoNotFound = new AccountInfoNotFound(
									ResponseStatus.FOURZ21.getText(), ResponseStatus.FOURZ21.getValue(), false);
							this.updateAccountInfo(accountInfoRequestMobileSave,
									ow.writeValueAsString(accountInfoNotFound));
							return ResponseEntity.status(HttpStatus.OK).body(accountInfoNotFound);
						}

					} else {
						AccountInfoNotFound accountInfoNotFound = new AccountInfoNotFound(
								ResponseStatus.FOURZ13.getText(), ResponseStatus.FOURZ13.getValue(), false);
						this.updateAccountInfo(accountInfoRequestMobileSave,
								ow.writeValueAsString(accountInfoNotFound));
						return ResponseEntity.status(HttpStatus.OK).body(accountInfoNotFound);
					}
				} else {
					AccountInfoNotFound accountInfoNotFound = new AccountInfoNotFound(ResponseStatus.FOURZ7.getText(),
							ResponseStatus.FOURZ7.getValue(), false);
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

	public void updateAccountInfo(AccountInfoRequestMobile accountInfoRequestMobileSave, String responseStr) {
		accountInfoRequestMobileSave.setResponseAt(new Timestamp(System.currentTimeMillis()));
		accountInfoRequestMobileSave.setHttpResponse(responseStr);
		accountInfoRequestMobileService.save(accountInfoRequestMobileSave);
	}

}
