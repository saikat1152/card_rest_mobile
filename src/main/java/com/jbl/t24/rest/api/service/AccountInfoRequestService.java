package com.jbl.t24.rest.api.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jbl.t24.rest.api.model.AccountInfoRequest;
import com.jbl.t24.rest.api.repository.AccountInfoRequestRepository;

@Service
@Transactional(readOnly = true)
public class AccountInfoRequestService {

	@Autowired
	private AccountInfoRequestRepository accountInfoRequestRepository;

	@Transactional(readOnly = false)
	public AccountInfoRequest save(AccountInfoRequest entity) {
		return accountInfoRequestRepository.save(entity);
	}

}
