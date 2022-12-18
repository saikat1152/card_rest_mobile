package com.jbl.api.rest.mobile.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jbl.api.rest.mobile.model.MobRequestLog;
import com.jbl.api.rest.mobile.repository.MobRequestLogRepository;

@Service
@Transactional(readOnly = true)
public class MobRequestLogService {

	@Autowired
	private MobRequestLogRepository requestLogRepository;

	@Transactional(readOnly = false)
	public MobRequestLog save(MobRequestLog entity) {
		return requestLogRepository.save(entity);
	}
}
