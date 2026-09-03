package com.jbl.api.rest.mobile.controller;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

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
import com.jbl.api.rest.mobile.common.model.FtResponse;
import com.jbl.api.rest.mobile.common.model.JwtErrorResponse;
import com.jbl.api.rest.mobile.custom.helper.CustomHelper;
import com.jbl.api.rest.mobile.custom.validation.CustomValidation;
import com.jbl.api.rest.mobile.enums.CBSResponseStr;
import com.jbl.api.rest.mobile.enums.MobFtStatus;
import com.jbl.api.rest.mobile.enums.ResponseStatus;
import com.jbl.api.rest.mobile.model.MobFtInfo;
import com.jbl.api.rest.mobile.service.JwtUserService;
import com.jbl.api.rest.mobile.service.MobAppConfigurationService;
import com.jbl.api.rest.mobile.service.MobFtInfoService;
import com.jbl.api.rest.mobile.tccUtility.TccUtility;

@RestController
@CrossOrigin
@RequestMapping("/mobile")
public class CbsFtController {

	@Autowired
	private MobFtInfoService mobFtInfoService;

	@Autowired
	private MobAppConfigurationService appConfigurationService;

	@Autowired
	private JwtUserService jwtUserService;

	@RequestMapping(value = "/ft", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> FundTrasfer(@RequestBody MobFtInfo mobFtInfo, HttpServletRequest httpServletRequest)
			throws Exception {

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
			return errorResponsePrepare(ResponseStatus.FOURZ17.getValue());
		}

		String transactionUniqueId = mobFtInfo.getTransactionUniqueId();
		String transactionId = mobFtInfo.getTransactionId();
		String debitAccNo = mobFtInfo.getDebitAccNo();
		String debitBranchCode = mobFtInfo.getDebitBranchCode();
		String creditAccNo = mobFtInfo.getCreditAccNo();
		String creditBranchCode = mobFtInfo.getCreditBranchCode();
		Double amount = mobFtInfo.getAmount();
		String currency = mobFtInfo.getCurrency();
		String ftDrDetails = mobFtInfo.getFtDrDetails();
		String ftCrDetails = mobFtInfo.getFtCrDetails();
		String ft_type = mobFtInfo.getFtType();
		Double incomeAmount = mobFtInfo.getIncomeAmount();
		Double vatAmount = mobFtInfo.getVatAmount();

		CustomHelper customHelper = new CustomHelper();

		// Mandatory field can't be empty or null
		if (customValidation.isBlankString(transactionUniqueId) || customValidation.isBlankString(transactionId)
				|| customValidation.isBlankString(debitAccNo) || customValidation.isBlankString(debitBranchCode)
				|| customValidation.isBlankString(creditAccNo) || customValidation.isBlankString(creditBranchCode)
				|| customValidation.isBlankDouble(amount) || customValidation.isBlankString(currency)
				|| customValidation.isBlankString(ftDrDetails) || customValidation.isBlankString(ftCrDetails)
				|| customValidation.isBlankString(ft_type)) {
			return errorResponsePrepare(ResponseStatus.FOURZ18.getValue());
		}

		if (customValidation.isBlankDouble(incomeAmount)) {
			incomeAmount = 0.00;
		}
		if (customValidation.isBlankDouble(vatAmount)) {
			vatAmount = 0.00;
		}

		// Check Remittance Unique Id Length, it should be 20 character length

		if (!customValidation.isRequiredLength(transactionUniqueId, 24)) {
			return errorResponsePrepare(ResponseStatus.FOURZ9.getValue());
		}

		// Debit Account length and Credit Account Length Check

		if (!customValidation.isAccountLengthValid(debitAccNo) || !customValidation.isAccountLengthValid(creditAccNo)) {
			return errorResponsePrepare(ResponseStatus.FOURZ12.getValue());
		}

		// Debit Account & Credit Account Co Code Length check, should be 4 character
		// in digit

		if (!customValidation.isRequiredLength(debitBranchCode, 4)
				|| !customValidation.isRequiredLength(creditBranchCode, 4)) {
			return errorResponsePrepare(ResponseStatus.FOURZ9.getValue());
		}

		// Input currency check and it should be BDT
		if (!currency.equals("BDT")) {
			return errorResponsePrepare(ResponseStatus.FOURZ23.getValue());
		}

		// Input FT type must be a valid one (Like ACMA, ACMU)
		List<String> ftTypes = Arrays.asList("ACMA", "ACMU", "ACQR", "ACMF", "ACSH", "ACFE", "ACRL");
		if (!ftTypes.contains(ft_type)) {
			return errorResponsePrepare(ResponseStatus.FOURZ34.getValue());
		}

		// Check Debit & credit account same or not
		if (debitAccNo.equals(creditAccNo)) {
			return errorResponsePrepare(ResponseStatus.FOURZ35.getValue());
		}

		// check this transaction if already exist or not in database by transaction
		// Unique Id, if exist and success just return result

		MobFtInfo mobFtInfoSaveExist = mobFtInfoService.findByTransactionUniqueId(transactionUniqueId);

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
			} else if (statusExist == MobFtStatus.PENDING.getValue()) {
				Long requestAtTime = mobFtInfoSaveExist.getRequestAt().getTime();
				Long timeDiffSec = (System.currentTimeMillis() - requestAtTime) / 1000;
				if (timeDiffSec <= 180) {
					return errorResponsePrepare(ResponseStatus.TWOZ4.getValue(), HttpStatus.OK);
				}
			}
		}

		/*
		 * // get application configuration value
		 * 
		 * MobAppConfiguration appConfiguration =
		 * appConfigurationService.findByModuleCode("MOBILEAPPS");
		 * 
		 * if (appConfiguration != null) { // check per transaction amount limit
		 * 
		 * if (appConfiguration.getMaxAmountPerTransaction() != 0 && amount >
		 * appConfiguration.getMaxAmountPerTransaction()) { return
		 * errorResponsePrepare(ResponseStatus.FOURZ26.getValue()); }
		 * 
		 * // check maximum total number of debit transaction per day
		 * 
		 * String todayDate =
		 * DateTimeFormatter.ofPattern("dd-MMM-yy").format(LocalDate.now()).toUpperCase(
		 * ); int todayDebitTransaction =
		 * mobFtInfoService.getTodayDebitTransaction(todayDate, debitAccNo); if
		 * (appConfiguration.getMaxDebitTransactionPerDay() != 0 &&
		 * todayDebitTransaction >= appConfiguration.getMaxDebitTransactionPerDay()) {
		 * return errorResponsePrepare(ResponseStatus.FOURZ28.getValue()); }
		 * 
		 * // check total amount of debit transaction per day
		 * 
		 * long todayDebitTransactionAmount =
		 * mobFtInfoService.getTodayDebitTransactionAmount(todayDate, debitAccNo); if
		 * (appConfiguration.getTotalTransactionDebitAmountPerDay() != 0 &&
		 * (todayDebitTransactionAmount + amount) > appConfiguration
		 * .getTotalTransactionDebitAmountPerDay()) { return
		 * errorResponsePrepare(ResponseStatus.FOURZ29.getValue()); }
		 * 
		 * // check maximum total number of credit transaction per day
		 * 
		 * int todayCreditTransaction =
		 * mobFtInfoService.getTodayCreditTransaction(todayDate, debitAccNo,
		 * creditAccNo); if (appConfiguration.getMaxCreditTransactionPerDay() != 0 &&
		 * todayCreditTransaction >= appConfiguration.getMaxCreditTransactionPerDay()) {
		 * return errorResponsePrepare(ResponseStatus.FOURZ30.getValue()); }
		 * 
		 * // check total amount of credit transaction per day
		 * 
		 * long todayCreditTransactionAmount =
		 * mobFtInfoService.getTodayCreditTransactionAmount(todayDate, creditAccNo); if
		 * (appConfiguration.getTotalTransactionCreditAmountPerDay() != 0 &&
		 * (todayCreditTransactionAmount + amount) > appConfiguration
		 * .getTotalTransactionCreditAmountPerDay()) { return
		 * errorResponsePrepare(ResponseStatus.FOURZ31.getValue()); } }
		 */

		ftDrDetails = (ftDrDetails.length() > 56) ? ftDrDetails.substring(0, 55) : ftDrDetails;
		ftDrDetails = ftDrDetails.replace(",", " ");
		ftCrDetails = (ftCrDetails.length() > 56) ? ftCrDetails.substring(0, 55) : ftCrDetails;
		ftCrDetails = ftCrDetails.replace(",", " ");

		String requestOFS = null;

		if (incomeAmount <= 0 && vatAmount <= 0) {
			requestOFS = "FUNDS.TRANSFER,JB.MOB/I/PROCESS//0,BD001" + debitBranchCode + ",,TRANSACTION.TYPE=" + ft_type
					+ ",DEBIT.CURRENCY=BDT,DEBIT.ACCT.NO=" + debitAccNo + ",CREDIT.ACCT.NO=" + creditAccNo
					+ ",DEBIT.AMOUNT=" + String.format("%.2f", amount) + ",FT.DR.DETAILS=" + ftDrDetails
					+ ",FT.CR.DETAILS=" + ftCrDetails + ",CARD.MRK.FT=BD001" + creditBranchCode + ",AT.UNIQUE.ID="
					+ transactionUniqueId + ",ORDERING.BANK=JBL,COMMISSION.CODE:1:1=WAIVE,CHARGE.CODE:1:1=WAIVE";
		} else if (incomeAmount > 0 && vatAmount > 0) {
			// For VAT/Commission, transaction will happen using credit branch to keep the
			// income on central branch/credited branch account

			requestOFS = "FUNDS.TRANSFER,JB.MOB/I/PROCESS//0,BD001" + creditBranchCode + ",,TRANSACTION.TYPE=" + ft_type
					+ ",DEBIT.CURRENCY=BDT,DEBIT.ACCT.NO=" + debitAccNo + ",CREDIT.ACCT.NO=" + creditAccNo
					+ ",DEBIT.AMOUNT=" + String.format("%.2f", amount) + ",FT.DR.DETAILS=" + ftDrDetails
					+ ",FT.CR.DETAILS=" + ftCrDetails + ",CARD.MRK.FT=BD001" + creditBranchCode + ",AT.UNIQUE.ID="
					+ transactionUniqueId
					+ ",ORDERING.BANK=JBL,CHARGE.CODE:1:1=WAIVE,COMMISSION.CODE:1:1=DEBIT PLUS CHARGES,COMMISSION.TYPE:1:1=MOBINC"
					+ ",COMMISSION.AMT:1:1=BDT" + String.format("%.2f", incomeAmount)
					+ ",COMMISSION.CODE:2:1=DEBIT PLUS CHARGES,COMMISSION.TYPE:2:1=MOBVAT,COMMISSION.AMT:2:1=BDT"
					+ String.format("%.2f", vatAmount);
		} else {
			return errorResponsePrepare(ResponseStatus.FOURZ18.getValue());
		}

		MobFtInfo mobFtInfoSave = null;
		ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();

		if (mobFtInfoSaveExist != null) {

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
			mobFtInfoSave.setFtDrDetails(ftDrDetails);
			mobFtInfoSave.setFtCrDetails(ftCrDetails);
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

		TccUtility tccUtility = new TccUtility();
		String responseData = tccUtility.sendRequest(requestOFS);
		mobFtInfoSave.setOfsResponse(responseData);

		if (customValidation.isBlankString(responseData) || responseData.length() <= 0) {

			return errorResponsePrepare(ResponseStatus.FIVEZ3.getValue(), HttpStatus.OK);
		} else if (responseData.equals("400") || responseData.equals("401") || responseData.equals("402")
				|| responseData.equals("403")) {

			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.OK, ResponseStatus.FIVEZ3.getValue());
			mobFtInfoSave.setStatus(MobFtStatus.FAILED.getValue());
			this.updateInfo(mobFtInfoSave, ow.writeValueAsString(jwtErrorResponse));
			return errorResponsePrepare(ResponseStatus.FIVEZ3.getValue(), HttpStatus.OK);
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
					} else if (responseData.contains(CBSResponseStr.customSameAccount.getText())) {
						ftResponse.setMessage(ResponseStatus.FOURZ35.getText());
						ftResponse.setResponseCode(ResponseStatus.FOURZ35.getValue());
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

	private ResponseEntity<?> errorResponsePrepare(int value) {
		JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST, value);
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
	}

	public ResponseEntity<?> errorResponsePrepare(int value, HttpStatus httpStatus) {
		JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(httpStatus, value);
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
	}

	public void updateInfo(MobFtInfo mobFtInfoSave, String responseStr) {
		mobFtInfoSave.setResponseAt(new Timestamp(System.currentTimeMillis()));
		mobFtInfoSave.setHttpResponse(responseStr);
		mobFtInfoService.save(mobFtInfoSave);
	}

}
