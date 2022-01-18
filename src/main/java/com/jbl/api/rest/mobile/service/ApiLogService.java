package com.jbl.api.rest.mobile.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jbl.api.rest.mobile.model.ApiLog;
import com.jbl.api.rest.mobile.repository.ApiLogRepository;

@Service
@Transactional(readOnly = true)
public class ApiLogService {

	@Autowired
	private ApiLogRepository apiLogRepository;

	public ApiLog save(ApiLog apiLog) {
		return apiLogRepository.save(apiLog);
	}

}
