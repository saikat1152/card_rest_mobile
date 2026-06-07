package com.jbl.api.rest.mobile.controller;

import org.springframework.web.bind.annotation.RestController;
import java.util.Objects;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.jbl.api.rest.mobile.common.model.AccountInfoNotFound;
import com.jbl.api.rest.mobile.common.model.CardInfoDetails;
import com.jbl.api.rest.mobile.common.model.CardInfoNotFound;
import com.jbl.api.rest.mobile.common.model.JwtErrorResponse;
import com.jbl.api.rest.mobile.custom.validation.CustomValidation;
import com.jbl.api.rest.mobile.enums.ResponseStatus;
import com.jbl.api.rest.mobile.model.CardEnqInfo;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jbl.api.rest.mobile.service.CardInfoRequestService;
import com.jbl.api.rest.mobile.service.JwtUserService;
import com.jbl.api.rest.mobile.tccUtility.TccUtility;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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
import com.fasterxml.jackson.databind.ObjectWriter;



@RestController
@CrossOrigin
@RequestMapping("/mobile/")
public class CardInfoController {

	@Autowired
	private JwtUserService jwtUserService;

	@Autowired
	private CardInfoRequestService cardInfoRequestService;

    @RequestMapping(value = "/card", method = RequestMethod.GET)
	public ResponseEntity<?> cardInfoValidationDetails(@Valid @NotBlank @RequestParam Map<String, String> requestParams,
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
		String cardNo = requestParams.get("cardNo");


		Objects.requireNonNull(accountNo);
		Objects.requireNonNull(cardNo);
		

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
		if (customValidation.isBlankString(cardNo)) {
			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST,
					ResponseStatus.FOURZ18.getValue());
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
		}

		TccUtility tccUtility = new TccUtility();

		String requestOFS = "ENQUIRY.SELECT,,,E.JBL.VCARD.STATUS,ACC.ID:EQ=" + accountNo
				+ ",CARD.NO:EQ=" + cardNo;

		String responseData = tccUtility.sendRequest(requestOFS);

		System.out.println("Response from TCC : " + responseData);

		CardEnqInfo cardEnqInfo = new CardEnqInfo();
		cardEnqInfo.setJwtUserName(userName);
		cardEnqInfo.setIp(remoteAddr);
		cardEnqInfo.setHostName(host);
		cardEnqInfo.setOfsRequest(requestOFS);
		cardEnqInfo.setOfsResponse(responseData);
		cardEnqInfo.setCardNo(cardNo);
	    // cardEnqInfo.setRequestAt(new Timestamp(System.currentTimeMillis()));
		CardEnqInfo cardEnqInfoSave = cardInfoRequestService.save(cardEnqInfo);

		System.out.println("Card Infomation to Save : " + cardEnqInfoSave);

		ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();

		if (responseData.equals("400") || responseData.equals("401") || responseData.equals("402")
				|| responseData.equals("403")) {
			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.OK, ResponseStatus.FIVEZ3.getValue());
			// this.updateAccountInfo(accountInfoRequestMobileSave, ow.writeValueAsString(jwtErrorResponse));
			return ResponseEntity.status(HttpStatus.OK).body(jwtErrorResponse);
		} else {
			try {
				String spiltData = responseData.replace(",DATA::DATA,", "");
				spiltData = spiltData.replace("\"", "");
				String[] requiredData = spiltData.split("\\|", -1);
				String statusCode = requiredData[0];

				if (statusCode.equals("00")) {
					// if (statusCode.contains("SUCCESS")) {
					CardInfoDetails cardInfo = new CardInfoDetails();
					cardInfo.setCardNo(requiredData[2]);
					cardInfo.setCardType(requiredData[3]);
					cardInfo.setCardName(requiredData[4]);
					cardInfo.setCellPhoneNo(requiredData[5]);
					cardInfo.setNidNumber(requiredData[6]);
					cardInfo.setCoCode(requiredData[7].replace("BD001", ""));
					cardInfo.setType(requiredData[8]);
					cardInfo.setCardStatus(requiredData[9]);

					// String IssueDate = requiredData[10];

					// DateTimeFormatter df = DateTimeFormatter.ofPattern("yyMMddHHmm");
					// LocalDateTime cardIssueDate = LocalDateTime.parse(IssueDate, df);

					cardInfo.setIssueDate(requiredData[10]);
					cardInfo.setExpiryDate(requiredData[11]);
					// cardInfo.setType(requiredData[8]);
					// cardInfo.setCardStatus(requiredData[9]);
					cardInfo.setKycStatus(requiredData[12]);
					cardInfo.setMessage(ResponseStatus.TWOZ0.getText());
					cardInfo.setResponseCode(ResponseStatus.TWOZ0.getValue());
		
			
					cardInfo.setMessage(ResponseStatus.TWOZ0.getText());
					cardInfo.setResponseCode(ResponseStatus.TWOZ0.getValue());
					// accountInfoRequestMobileSave.setStatus(true);
					
					/////////////////////////    alada   /////////////////
					ObjectMapper mapper = new ObjectMapper();
					String json = mapper.writeValueAsString(cardInfo);
					// cardEnqInfo.setSentResponse(cardInfo.toString());
					
					cardEnqInfo.setSentResponse(json);
					cardInfoRequestService.save(cardEnqInfo);
					/////////////////////////    alada   /////////////////
					
					// this.updateAccountInfo(accountInfoRequestMobileSave, ow.writeValueAsString(accountInfo));
					return ResponseEntity.status(HttpStatus.OK).body(cardInfo);

				} else if (statusCode.equals("01") || responseData.contains("FAIL")) {
					CardInfoNotFound cardInfoNotFound = new CardInfoNotFound(HttpStatus.OK,ResponseStatus.FOURZ37.getText(),
							ResponseStatus.FOURZ37.getValue(), false);
					// this.updateAccountInfo(accountInfoRequestMobileSave, ow.writeValueAsString(accountInfoNotFound));
					return ResponseEntity.status(HttpStatus.OK).body(cardInfoNotFound);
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
					// this.updateAccountInfo(accountInfoRequestMobileSave, ow.writeValueAsString(accountInfoNotFound));
					return ResponseEntity.status(HttpStatus.OK).body(accountInfoNotFound);
				}

			} catch (Exception e) {
				AccountInfoNotFound accountInfoNotFound = new AccountInfoNotFound(ResponseStatus.FIVEZ0.getText(),
						ResponseStatus.FIVEZ0.getValue(), false);
				// this.updateAccountInfo(accountInfoRequestMobileSave, ow.writeValueAsString(accountInfoNotFound));
				return ResponseEntity.status(HttpStatus.OK).body(accountInfoNotFound);
			}

		}
	}
}
