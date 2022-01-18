package com.jbl.api.rest.mobile.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jbl.api.rest.mobile.model.AppConfiguration;
import com.jbl.api.rest.mobile.repository.AppConfigurationRepository;

@Service
@Transactional
public class AppConfigurationService {

	@Autowired
	private AppConfigurationRepository appConfigurationRepository;

	public List<AppConfiguration> findAll() {
		return appConfigurationRepository.findAll();
	}

	public AppConfiguration findOne(Integer id) {
		return appConfigurationRepository.getById(id);
	}

	@Transactional
	public AppConfiguration save(AppConfiguration entity) {
		return appConfigurationRepository.save(entity);
	}

	@Transactional
	public void delete(AppConfiguration entity) {
		appConfigurationRepository.delete(entity);
	}

	public AppConfiguration findByModuleCode(String moduleCode) {
		return appConfigurationRepository.findByModuleCode(moduleCode);
	}
}
