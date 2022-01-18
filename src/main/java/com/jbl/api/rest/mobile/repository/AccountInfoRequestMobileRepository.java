package com.jbl.api.rest.mobile.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.jbl.api.rest.mobile.model.AccountInfoRequestMobile;

@Repository
public interface AccountInfoRequestMobileRepository extends JpaRepository<AccountInfoRequestMobile, Integer> {

}
