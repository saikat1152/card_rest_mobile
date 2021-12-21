package com.jbl.t24.rest.api.service;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jbl.t24.rest.api.common.model.IResponseCountByDate;
import com.jbl.t24.rest.api.common.model.IResponseTxCountByDate;
import com.jbl.t24.rest.api.common.model.RemitterInfoFilter;
import com.jbl.t24.rest.api.model.RemitterInfo;
import com.jbl.t24.rest.api.repository.RemitterInfoRepository;

@Service
@Transactional(readOnly = true)
public class RemitterInfoService {

	@Autowired
	private RemitterInfoRepository remitterInfoRepository;

	@Transactional(readOnly = false)
	public RemitterInfo save(RemitterInfo entity) {
		return remitterInfoRepository.save(entity);
	}

	public RemitterInfo findByRemittanceUniqueId(String remittanceUniqueId) {
		return remitterInfoRepository.findByRemittanceUniqueId(remittanceUniqueId);
	}

	// Finding All number of transaction of every exchange house of a particular
	// date
	public List<IResponseTxCountByDate> findNumberOfTxAtDate(LocalDate responseAt) {

		return remitterInfoRepository.findNumberOfTxAtDate(responseAt);

	}

	// Finding the number of transaction of a exchange house at a particular date
	public List<IResponseCountByDate> findNumberOfTrByExchangeAndDateWise(@Param("creditedDate") LocalDate  creditedDate,
			String coveredAccount) {

		return remitterInfoRepository.findNumberOfTrByExchangeAndDateWise(creditedDate, coveredAccount);
	}

	// Finding number of transaction for each exchange house at particular date for
	// a particular branch
	/*
	 * public List<RemitterInfo> findNumberOfTrByBrCodeAndDate(@Param("responseAt")
	 * String responseAt, String branchCode){ return
	 * remitterInfoRepository.findNumberOfTrByBrCodeAndDate(responseAt, branchCode);
	 * }
	 */

	public IResponseCountByDate findByBranchCodeAndDate(LocalDate creditedDate, String branchCode) {
		return remitterInfoRepository.findByBranchCodeAndDate(creditedDate, branchCode);
	}

	public long getTotalSuccessTransaction() {
		return remitterInfoRepository.getTotalSuccessTransaction();
	}
	
	public double getTotalSuccessAmount() {
		return remitterInfoRepository.getTotalSuccessAmount();
	}
	
	public List<RemitterInfoFilter> findByCoveredAccountAndCreditedDate(String coveredAccount,LocalDate date){
		return remitterInfoRepository.findByCoveredAccountAndCreditedDate(coveredAccount, date);
	}
	
	public List<RemitterInfoFilter> findByBranchCodeAndCreditedDate(String branchCode,LocalDate date){
		return remitterInfoRepository.findByBranchCodeAndCreditedDate(branchCode, date);
	}
	
	public List<RemitterInfoFilter> findByCreditedDate(LocalDate date){
		return remitterInfoRepository.findByCreditedDate(date);
	}
	
}
