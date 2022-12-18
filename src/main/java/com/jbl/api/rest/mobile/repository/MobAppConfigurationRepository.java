package com.jbl.api.rest.mobile.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.jbl.api.rest.mobile.model.MobAppConfiguration;

@Repository
public interface MobAppConfigurationRepository extends JpaRepository<MobAppConfiguration, Integer> {

	MobAppConfiguration findByModuleCode(String moduleCode);
}