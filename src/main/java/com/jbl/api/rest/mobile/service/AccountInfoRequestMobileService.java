package com.jbl.api.rest.mobile.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jbl.api.rest.mobile.model.AccountInfoRequestMobile;
import com.jbl.api.rest.mobile.repository.AccountInfoRequestMobileRepository;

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
