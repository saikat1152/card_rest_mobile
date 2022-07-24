package com.jbl.api.rest.mobile.controller;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.jbl.api.rest.mobile.model.MobAccountMarker;
import com.jbl.api.rest.mobile.service.JwtUserService;

@RestController
@CrossOrigin
@RequestMapping("/mobile/")
public class CbsAccountController {

	@Autowired
	private JwtUserService jwtUserService;

	@RequestMapping(value = "/marker", method = RequestMethod.POST, consumes = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> accountMarker(@RequestBody MobAccountMarker mobAccountMarker,
			HttpServletRequest httpServletRequest) throws Exception {

		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("OKK");
	}

}
