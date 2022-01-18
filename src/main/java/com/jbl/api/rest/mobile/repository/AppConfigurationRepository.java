package com.jbl.api.rest.mobile.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.jbl.api.rest.mobile.model.AppConfiguration;

@Repository
public interface AppConfigurationRepository extends JpaRepository<AppConfiguration, Integer> {

	AppConfiguration findByModuleCode(String moduleCode);
}