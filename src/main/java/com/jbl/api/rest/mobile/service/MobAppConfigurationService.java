package com.jbl.api.rest.mobile.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jbl.api.rest.mobile.model.MobAppConfiguration;
import com.jbl.api.rest.mobile.repository.MobAppConfigurationRepository;

@Service
@Transactional
public class MobAppConfigurationService {

	@Autowired
	private MobAppConfigurationRepository appConfigurationRepository;

	public List<MobAppConfiguration> findAll() {
		return appConfigurationRepository.findAll();
	}

	public MobAppConfiguration findOne(Integer id) {
		return appConfigurationRepository.getById(id);
	}

	@Transactional
	public MobAppConfiguration save(MobAppConfiguration entity) {
		return appConfigurationRepository.save(entity);
	}

	@Transactional
	public void delete(MobAppConfiguration entity) {
		appConfigurationRepository.delete(entity);
	}

	public MobAppConfiguration findByModuleCode(String moduleCode) {
		return appConfigurationRepository.findByModuleCode(moduleCode);
	}
}
