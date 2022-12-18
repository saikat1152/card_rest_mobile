package com.jbl.api.rest.mobile.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jbl.api.rest.mobile.model.MobAccountInfoRequest;
import com.jbl.api.rest.mobile.repository.MobAccountInfoRequestRepository;

@Service
@Transactional(readOnly = true)
public class MobAccountInfoRequestService {

	@Autowired
	private MobAccountInfoRequestRepository mobAccountInfoRequestRepository;

	@Transactional(readOnly = false)
	public MobAccountInfoRequest save(MobAccountInfoRequest entity) {
		return mobAccountInfoRequestRepository.save(entity);
	}

}
