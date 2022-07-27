package com.jbl.api.rest.mobile.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jbl.api.rest.mobile.model.MobAccountMarker;
import com.jbl.api.rest.mobile.repository.MobAccountMarkerRepository;

@Service
@Transactional(readOnly = true)
public class MobAccountMarkerService {

	@Autowired
	private MobAccountMarkerRepository mobAccountMarkerRepository;

	@Transactional(readOnly = false)
	public MobAccountMarker save(MobAccountMarker entity) {
		return mobAccountMarkerRepository.save(entity);
	}

	public MobAccountMarker findByAccountNo(String accountNo) {
		return mobAccountMarkerRepository.findByAccountNo(accountNo);
	}
}
