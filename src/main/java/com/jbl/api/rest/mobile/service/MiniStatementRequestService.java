package com.jbl.api.rest.mobile.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jbl.api.rest.mobile.model.MiniStatementRequest;
import com.jbl.api.rest.mobile.repository.MiniStatementRequestRepository;

@Service
@Transactional(readOnly = true)
public class MiniStatementRequestService {

	@Autowired
	private MiniStatementRequestRepository miniStatementRequestRepository;

	@Transactional(readOnly = false)
	public MiniStatementRequest save(MiniStatementRequest entity) {
		return miniStatementRequestRepository.save(entity);
	}

}
