package com.jbl.t24.rest.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jbl.t24.rest.api.model.MobFtInfo;

public interface MobFtInfoRepo extends JpaRepository<MobFtInfo, Integer> {

	MobFtInfo findByTransactionUniqueId(String transactionUniqueId);
}
