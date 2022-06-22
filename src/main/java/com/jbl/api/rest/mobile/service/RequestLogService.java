package com.jbl.api.rest.mobile.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jbl.api.rest.mobile.model.RequestLog;
import com.jbl.api.rest.mobile.repository.RequestLogRepository;

@Service
@Transactional(readOnly = true)
public class RequestLogService {

	@Autowired
	private RequestLogRepository requestLogRepository;

	@Transactional(readOnly = false)
	public RequestLog save(RequestLog entity) {
		return requestLogRepository.save(entity);
	}
}
