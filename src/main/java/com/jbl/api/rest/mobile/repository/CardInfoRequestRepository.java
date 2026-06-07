package com.jbl.api.rest.mobile.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.jbl.api.rest.mobile.model.CardEnqInfo;

@Repository
public interface CardInfoRequestRepository extends JpaRepository<CardEnqInfo, Integer> {

    
    // Custom query methods can be added here if needed
}

