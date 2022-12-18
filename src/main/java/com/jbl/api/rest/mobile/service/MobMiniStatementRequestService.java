package com.jbl.api.rest.mobile.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jbl.api.rest.mobile.model.MobMiniStatementRequest;
import com.jbl.api.rest.mobile.repository.MobMiniStatementRequestRepository;

@Service
@Transactional(readOnly = true)
public class MobMiniStatementRequestService {

	@Autowired
	private MobMiniStatementRequestRepository miniStatementRequestRepository;

	@Transactional(readOnly = false)
	public MobMiniStatementRequest save(MobMiniStatementRequest entity) {
		return miniStatementRequestRepository.save(entity);
	}

}
