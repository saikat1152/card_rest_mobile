package com.jbl.api.rest.mobile.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jbl.api.rest.mobile.model.MobFtInfo;
import com.jbl.api.rest.mobile.repository.MobFtInfoRepo;

@Service
@Transactional(readOnly = true)
public class MobFtInfoService {

	@Autowired
	private MobFtInfoRepo mobFtInfoRepository;

	@Transactional(readOnly = false)
	@Modifying
	// @Async("threadPollTaskExecutor")
	public MobFtInfo save(MobFtInfo entity) {
		return mobFtInfoRepository.save(entity);
	}

	public MobFtInfo findByTransactionUniqueId(String transactionUniqueId) {
		return mobFtInfoRepository.findByTransactionUniqueId(transactionUniqueId);
	}

	public int getTodayDebitTransaction(String todayDate, String debitAccNo) {
		return mobFtInfoRepository.findTodayDebitTransaction(todayDate, debitAccNo);
	}

	public long getTodayDebitTransactionAmount(String todayDate, String debitAccNo) {
		return mobFtInfoRepository.findTodayDebitTransactionAmount(todayDate, debitAccNo);
	}
	
	public int getTodayCreditTransaction(String todayDate, String debitAccNo, String creditAccNo) {
		return mobFtInfoRepository.findTodayCreditTransaction(todayDate, debitAccNo, creditAccNo);
	}

	public long getTodayCreditTransactionAmount(String todayDate, String creditAccNo) {
		return mobFtInfoRepository.findTodayCreditTransactionAmount(todayDate, creditAccNo);
	}

}
