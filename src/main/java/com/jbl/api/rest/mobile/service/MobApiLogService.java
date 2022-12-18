package com.jbl.api.rest.mobile.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jbl.api.rest.mobile.model.MobApiLog;
import com.jbl.api.rest.mobile.repository.MobApiLogRepository;

@Service
@Transactional(readOnly = true)
public class MobApiLogService {

	@Autowired
	private MobApiLogRepository apiLogRepository;

	public MobApiLog save(MobApiLog apiLog) {
		return apiLogRepository.save(apiLog);
	}

}
