package com.jbl.t24.rest.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jbl.t24.rest.api.model.AccountInfoRequest;

public interface AccountInfoRequestRepository extends JpaRepository<AccountInfoRequest, Integer> {

}
