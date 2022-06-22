package com.jbl.api.rest.mobile.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.jbl.api.rest.mobile.model.RequestLog;

@Repository
public interface RequestLogRepository extends JpaRepository<RequestLog, Integer> {

}
