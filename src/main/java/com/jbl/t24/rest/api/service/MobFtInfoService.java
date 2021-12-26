package com.jbl.t24.rest.api.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// import com.jbl.tccUtility.TccUtility;
import com.jbl.t24.rest.api.model.MobFtInfo;
import com.jbl.t24.rest.api.repository.MobFtInfoRepo;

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

}
