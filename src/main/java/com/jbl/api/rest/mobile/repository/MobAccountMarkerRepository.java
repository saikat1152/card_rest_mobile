package com.jbl.api.rest.mobile.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jbl.api.rest.mobile.model.MobAccountMarker;

public interface MobAccountMarkerRepository extends JpaRepository<MobAccountMarker, Integer> {

	MobAccountMarker findByAccountNo(String accountNo);
}
