package com.jbl.t24.rest.api.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jbl.t24.rest.api.model.AccountInfoRequestMobile;
import com.jbl.t24.rest.api.repository.AccountInfoRequestMobileRepository;

@Service
@Transactional(readOnly = true)
public class AccountInfoRequestMobileService {

	@Autowired
	private AccountInfoRequestMobileRepository accountInfoRequestMobileRepository;

	@Transactional(readOnly = false)
	public AccountInfoRequestMobile save(AccountInfoRequestMobile entity) {
		return accountInfoRequestMobileRepository.save(entity);
	}

}
