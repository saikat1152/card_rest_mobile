package com.jbl.t24.rest.api.controller;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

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
import com.jbl.t24.rest.api.common.model.FtResponse;
import com.jbl.t24.rest.api.common.model.JwtErrorResponse;
import com.jbl.t24.rest.api.custom.helper.CustomHelper;
import com.jbl.t24.rest.api.custom.validation.CustomValidation;
import com.jbl.t24.rest.api.enums.CBSResponseStr;
import com.jbl.t24.rest.api.enums.MobFtStatus;
import com.jbl.t24.rest.api.enums.ResponseStatus;
import com.jbl.t24.rest.api.model.AppConfiguration;
import com.jbl.t24.rest.api.model.JwtUser;
import com.jbl.t24.rest.api.model.MobFtInfo;
import com.jbl.t24.rest.api.service.AppConfigurationService;
import com.jbl.t24.rest.api.service.JwtUserService;
import com.jbl.t24.rest.api.service.MobFtInfoService;
import com.jbl.t24.rest.api.tccUtility.TccUtility;

@RestController
@CrossOrigin
@RequestMapping("/mobile")
public class CbsFtController {

	@Autowired
	private MobFtInfoService mobFtInfoService;

	@Autowired
	private AppConfigurationService appConfigurationService;

	@Autowired
	private JwtUserService jwtUserService;

	@RequestMapping(value = "/ft", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> FundTrasfer(@RequestBody MobFtInfo mobFtInfo, HttpServletRequest httpServletRequest)
			throws Exception {

		// Check request IP and validate this IP in accept list

		String remoteAddr = httpServletRequest.getHeader("X-FORWARDED-FOR");
		if (remoteAddr == null) {
			remoteAddr = httpServletRequest.getRemoteAddr();
		}
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		String userName = authentication.getName();
		boolean status = this.checkRequestIP(userName, remoteAddr);

		if (!status) {
			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST,
					ResponseStatus.FOURZ17.getText(), ResponseStatus.FOURZ17.getValue());
			// this.updateInfo(apiLog, ow.writeValueAsString(jwtErrorResponse));
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
		}

		String transactionUniqueId = mobFtInfo.getTransactionUniqueId();
		String transactionId = mobFtInfo.getTransactionId();
		String debitAccNo = mobFtInfo.getDebitAccNo();
		String debitBranchCode = mobFtInfo.getDebitBranchCode();
		String creditAccNo = mobFtInfo.getCreditAccNo();
		String creditBranchCode = mobFtInfo.getCreditBranchCode();
		Double amount = mobFtInfo.getAmount();
		String currency = mobFtInfo.getCurrency();
		String purpose = mobFtInfo.getPurpose();
		String ft_type = mobFtInfo.getFtType();

		CustomValidation customValidation = new CustomValidation();
		CustomHelper customHelper = new CustomHelper();

		// Mandatory field can't be empty or null
		if (customValidation.isBlankString(transactionUniqueId) || customValidation.isBlankString(transactionId)
				|| customValidation.isBlankString(debitAccNo) || customValidation.isBlankString(debitBranchCode)
				|| customValidation.isBlankString(creditAccNo) || customValidation.isBlankString(creditBranchCode)
				|| customValidation.isBlankDouble(amount) || customValidation.isBlankString(currency)
				|| customValidation.isBlankString(purpose) || customValidation.isBlankString(ft_type)) {
			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST,
					ResponseStatus.FOURZ18.getText(), ResponseStatus.FOURZ18.getValue());
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
		}

		// Check Remittance Unique Id Length, it should be 20 character length

		if (!customValidation.isRequiredLength(transactionUniqueId, 24)) {

			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST,
					ResponseStatus.FOURZ9.getText(), ResponseStatus.FOURZ9.getValue());
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
		}

		// Debit Account length and Credit Account Length Check

		if (!customValidation.isAccountLengthValid(debitAccNo) || !customValidation.isAccountLengthValid(creditAccNo)) {
			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST,
					ResponseStatus.FOURZ12.getText(), ResponseStatus.FOURZ12.getValue());
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
		}

		// Debit Account & Credit Account Co Code Length check, should be 4 character
		// in digit

		if (!customValidation.isRequiredLength(debitBranchCode, 4)
				|| !customValidation.isRequiredLength(creditBranchCode, 4)) {
			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST,
					ResponseStatus.FOURZ9.getText(), ResponseStatus.FOURZ9.getValue());
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
		}

		// Input currency check and it should be BDT
		if (!currency.equals("BDT")) {
			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST,
					ResponseStatus.FOURZ23.getText(), ResponseStatus.FOURZ23.getValue());
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
		}

		// Check parameter value and limit from apps configuration table

		AppConfiguration appConfiguration = appConfigurationService.findByModuleCode("MOBILEAPPS");

		System.out.println(appConfiguration.getMaxAmountPerTransaction());
		
		

		String ftCrDetails = purpose + "-" + ft_type;
		ftCrDetails = (ftCrDetails.length() > 56) ? ftCrDetails.substring(0, 56) : ftCrDetails;
		ftCrDetails = ftCrDetails.replace(",", " ");

		String requestOFS = "FUNDS.TRANSFER,JB.MOB/I/PROCESS//0,BD001" + debitBranchCode
				+ ",,DEBIT.CURRENCY=BDT,DEBIT.ACCT.NO=" + debitAccNo + ",CREDIT.ACCT.NO=" + creditAccNo
				+ ",DEBIT.AMOUNT=" + amount + ",FT.DR.DETAILS=" + transactionId + ",FT.CR.DETAILS=" + ftCrDetails
				+ ",CARD.MRK.FT=BD001" + creditBranchCode + ",AT.UNIQUE.ID=" + transactionUniqueId
				+ ",ORDERING.BANK=JBL";

		String host = httpServletRequest.getRemoteHost();

		MobFtInfo mobFtInfoSave = null;

		// check this trasaction if already exist or not in database by transaction
		// Unique Id, if exist and success just return result

		MobFtInfo mobFtInfoSaveExist = mobFtInfoService.findByTransactionUniqueId(transactionUniqueId);

		ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();

		if (mobFtInfoSaveExist != null) {
			int statusExist = mobFtInfoSaveExist.getStatus();
			if (statusExist == MobFtStatus.SUCCESS.getValue()) {
				FtResponse ftResponse = new FtResponse();
				ftResponse.setStatus(HttpStatus.OK);
				ftResponse.setTransactionUniqueId(transactionUniqueId);
				ftResponse.setFtRef(mobFtInfoSaveExist.getFtRef());
				ftResponse.setMessage(ResponseStatus.TWOZ2.getText());
				ftResponse.setResponseCode(ResponseStatus.TWOZ2.getValue());
				ftResponse.setCreditedDate(mobFtInfoSaveExist.getCreditedDate());
				return ResponseEntity.status(HttpStatus.OK).body(ftResponse);
			}
			mobFtInfoSave = mobFtInfoSaveExist;

			// update amount and request ofs and others info

			mobFtInfoSave.setOfsRequest(requestOFS);
			mobFtInfoSave.setTransactionId(transactionId);
			mobFtInfoSave.setDebitAccNo(debitAccNo);
			mobFtInfoSave.setDebitBranchCode(debitBranchCode);
			mobFtInfoSave.setCreditAccNo(creditAccNo);
			mobFtInfoSave.setCreditBranchCode(creditBranchCode);
			mobFtInfoSave.setAmount(amount);
			mobFtInfoSave.setCurrency(currency);
			mobFtInfoSave.setPurpose(purpose);
			mobFtInfoSave.setFtType(ft_type);
			mobFtInfoSave.setIp(remoteAddr);
			mobFtInfoSave.setHostName(host);
			mobFtInfoSave.setRequestAt(new Timestamp(System.currentTimeMillis()));

		} else {
			// save remitter data into RemitterInfo table

			mobFtInfo.setIp(remoteAddr);
			mobFtInfo.setHostName(host);
			mobFtInfo.setStatus(MobFtStatus.PENDING.getValue());
			mobFtInfo.setOfsRequest(requestOFS);
			mobFtInfo.setRequestAt(new Timestamp(System.currentTimeMillis()));
			mobFtInfoSave = mobFtInfoService.save(mobFtInfo);
		}

		// System.out.println("requestOFS: " + requestOFS);
		TccUtility tccUtility = new TccUtility();
		String responseData = tccUtility.sendRequest(requestOFS);
		mobFtInfoSave.setOfsResponse(responseData);
		// System.out.println("responseData " + responseData);

		if (customValidation.isBlankString(responseData) || responseData.length() <= 0) {

			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.OK, ResponseStatus.FIVEZ3.getText(),
					ResponseStatus.FIVEZ3.getValue());

			return ResponseEntity.status(HttpStatus.OK).body(jwtErrorResponse);

		} else if (responseData.equals("400") || responseData.equals("401") || responseData.equals("402")
				|| responseData.equals("403")) {

			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.OK, ResponseStatus.FIVEZ3.getText(),
					ResponseStatus.FIVEZ3.getValue());

			mobFtInfoSave.setStatus(MobFtStatus.FAILED.getValue());
			this.updateInfo(mobFtInfoSave, ow.writeValueAsString(jwtErrorResponse));
			return ResponseEntity.status(HttpStatus.OK).body(jwtErrorResponse);
		} else {
			FtResponse ftResponse = new FtResponse();
			ftResponse.setStatus(HttpStatus.OK);
			ftResponse.setTransactionUniqueId(transactionUniqueId);

			try {

				String[] spiltData = responseData.split(",");
				String[] firstPart = spiltData[0].split("/");
				String statusFlag = firstPart[2];

				if (statusFlag.equals("1")) {
					String ftRef = firstPart[0];
					LocalDateTime creditedDate = customHelper.getDateTimeFromOfsResponse(responseData);

					ftResponse.setFtRef(ftRef);
					ftResponse.setMessage(ResponseStatus.TWOZ0.getText());
					ftResponse.setResponseCode(ResponseStatus.TWOZ0.getValue());
					ftResponse.setCreditedDate(creditedDate);

					mobFtInfoSave.setFtRef(ftRef);
					mobFtInfoSave.setCreditedDate(creditedDate);
					mobFtInfoSave.setStatus(MobFtStatus.SUCCESS.getValue());
				} else {

					if (responseData.contains(CBSResponseStr.alreadySuccessDuplicate.getText())) {

						String duplicateSuccess[] = responseData.split(",");
						String[] secondPart = duplicateSuccess[1].split("-");
						String ftRef = secondPart[2];
						String dateTime = secondPart[3];

						DateTimeFormatter df = DateTimeFormatter.ofPattern("yyMMddHHmm");
						LocalDateTime creditedDate = LocalDateTime.parse(dateTime, df);

						ftResponse.setFtRef(ftRef);
						ftResponse.setMessage(ResponseStatus.TWOZ2.getText());
						ftResponse.setResponseCode(ResponseStatus.TWOZ2.getValue());
						ftResponse.setCreditedDate(creditedDate);

						mobFtInfoSave.setFtRef(ftRef);
						mobFtInfoSave.setCreditedDate(creditedDate);
						mobFtInfoSave.setStatus(MobFtStatus.SUCCESS.getValue());
					} else if (responseData.contains(CBSResponseStr.failedDuplicate.getText())) {
						ftResponse.setMessage(ResponseStatus.TWOZ3.getText());
						ftResponse.setResponseCode(ResponseStatus.TWOZ3.getValue());
						mobFtInfoSave.setStatus(MobFtStatus.FAILED.getValue());
					} else if (responseData.contains(CBSResponseStr.debitAccountMissing.getText())
							|| responseData.contains(CBSResponseStr.customDebitAccountMissing.getText())) {
						ftResponse.setMessage(ResponseStatus.FOURZ10.getText());
						ftResponse.setResponseCode(ResponseStatus.FOURZ10.getValue());
						mobFtInfoSave.setStatus(MobFtStatus.FAILED.getValue());
					} else if (responseData.contains(CBSResponseStr.creditAccountMissing.getText())
							|| responseData.contains(CBSResponseStr.customCreditAccountMissing.getText())) {
						ftResponse.setMessage(ResponseStatus.FOURZ7.getText());
						ftResponse.setResponseCode(ResponseStatus.FOURZ7.getValue());
						mobFtInfoSave.setStatus(MobFtStatus.FAILED.getValue());
					} else if (responseData.contains(CBSResponseStr.customDebitAccountCategoryInvalid.getText())) {
						ftResponse.setMessage(ResponseStatus.FOURZ24.getText());
						ftResponse.setResponseCode(ResponseStatus.FOURZ24.getValue());
						mobFtInfoSave.setStatus(MobFtStatus.FAILED.getValue());
					} else if (responseData.contains(CBSResponseStr.customCreditAccountCategoryInvalid.getText())) {
						ftResponse.setMessage(ResponseStatus.FOURZ25.getText());
						ftResponse.setResponseCode(ResponseStatus.FOURZ25.getValue());
						mobFtInfoSave.setStatus(MobFtStatus.FAILED.getValue());
					} else if (responseData.contains(CBSResponseStr.customDebitAccountCoCodeMissing.getText())) {
						ftResponse.setMessage(ResponseStatus.FOURZ11.getText());
						ftResponse.setResponseCode(ResponseStatus.FOURZ11.getValue());
						mobFtInfoSave.setStatus(MobFtStatus.FAILED.getValue());
					} else if (responseData.contains(CBSResponseStr.customCreditAccountCoCodeMissing.getText())) {
						ftResponse.setMessage(ResponseStatus.FOURZ20.getText());
						ftResponse.setResponseCode(ResponseStatus.FOURZ20.getValue());
						mobFtInfoSave.setStatus(MobFtStatus.FAILED.getValue());
					} else if (responseData.contains(CBSResponseStr.debitAccountLessBalance.getText())
							|| responseData.contains(CBSResponseStr.lockedAmountBalance.getText())) {
						ftResponse.setMessage(ResponseStatus.FOURZ14.getText());
						ftResponse.setResponseCode(ResponseStatus.FOURZ14.getValue());
						mobFtInfoSave.setStatus(MobFtStatus.FAILED.getValue());
					} else {
						mobFtInfoSave.setStatus(MobFtStatus.FAILED.getValue());
						ftResponse.setMessage(ResponseStatus.TWOZ1.getText());
						ftResponse.setResponseCode(ResponseStatus.TWOZ1.getValue());
					}
					ftResponse.setAdditionalInfo(responseData);
				}
				this.updateInfo(mobFtInfoSave, ow.writeValueAsString(ftResponse));
				return ResponseEntity.status(HttpStatus.OK).body(ftResponse);

			} catch (Exception e) {
				if (responseData.contains(CBSResponseStr.cbsCredentialIssue.getText())) {
					ftResponse.setMessage(ResponseStatus.FIVEZ3.getText());
					ftResponse.setResponseCode(ResponseStatus.FIVEZ3.getValue());
				} else {
					ftResponse.setMessage(ResponseStatus.TWOZ1.getText());
					ftResponse.setResponseCode(ResponseStatus.TWOZ1.getValue());
				}
				ftResponse.setAdditionalInfo(responseData);
				mobFtInfoSave.setStatus(MobFtStatus.FAILED.getValue());
				this.updateInfo(mobFtInfoSave, ow.writeValueAsString(ftResponse));
				return ResponseEntity.status(HttpStatus.OK).body(ftResponse);
			}
		}
	}

	public boolean checkRequestIP(String username, String remoteAddr) {
		try {
			JwtUser jwtUser = jwtUserService.findByUserName(username);
			String allowIP = jwtUser.getWhitelistIp().trim();
			String[] spiltData = allowIP.split(",");

			String[] splitRemoteAddrs = remoteAddr.split(",");

			for (String remoteIpValue : splitRemoteAddrs) {
				for (String ipValue : spiltData) {
					remoteIpValue = remoteIpValue.trim();
					if (remoteIpValue.equals(ipValue)) {
						return true;
					}
				}
			}
			return false;
		} catch (Exception e) {
			System.out.println(e);
		}
		return false;
	}

	public void updateInfo(MobFtInfo mobFtInfoSave, String responseStr) {
		mobFtInfoSave.setResponseAt(new Timestamp(System.currentTimeMillis()));
		mobFtInfoSave.setHttpResponse(responseStr);
		mobFtInfoService.save(mobFtInfoSave);
	}

}
