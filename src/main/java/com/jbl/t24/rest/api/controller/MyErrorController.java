package com.jbl.t24.rest.api.controller;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import com.jbl.t24.rest.api.common.model.JwtErrorResponse;
import com.jbl.t24.rest.api.enums.ResponseStatus;

@Controller
public class MyErrorController implements ErrorController {

	@RequestMapping("/error")
	public ResponseEntity<?> handleError() {
		JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST,
				ResponseStatus.FOURZ4.getText(), ResponseStatus.FOURZ4.getValue());
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
	}

}
