package com.jbl.api.bangla.qr.config;

import java.io.IOException;
import java.io.OutputStream;
import java.io.Serializable;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jbl.api.bangla.qr.enums.ResponseStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint, Serializable {

	private static final long serialVersionUID = -7858869558953243875L;

	private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationEntryPoint.class);

	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException authException) throws IOException {

		int responsecode = ResponseStatus.FIVEZ0.getValue();
		String message = ResponseStatus.FIVEZ0.getText();

		if (authException instanceof BadCredentialsException) {
			responsecode = ResponseStatus.FOURZ1.getValue();
			message = ResponseStatus.FOURZ1.getText();
		}

		if (authException instanceof InsufficientAuthenticationException) {
			responsecode = ResponseStatus.FOURZ3.getValue();
			message = ResponseStatus.FOURZ3.getText();
		}

		if (authException instanceof DisabledException) {
			responsecode = ResponseStatus.FOURZ19.getValue();
			message = ResponseStatus.FOURZ19.getText();
		}

		String remoteAddr = request.getHeader("X-FORWARDED-FOR");
		if (remoteAddr == null) {
			remoteAddr = request.getRemoteAddr();
		}
		String uri = UriComponentsBuilder.fromHttpRequest(new ServletServerHttpRequest(request)).build().toUriString();

		// Use SLF4J for logging
		logger.error("Authentication Error: IP={}, URI={}, Code={}, Message={}", remoteAddr, uri, responsecode, message);

		// Prepare output JSON data

		Map<String, Object> data = new HashMap<>();
		data.put("status", HttpStatus.INTERNAL_SERVER_ERROR);
		data.put("message", message);
		data.put("responseCode", responsecode);
		data.put("timestamp", new SimpleDateFormat("E, dd MM Y HH:mm:ss z").format(new Date()));

		// output data for JSON response

		response.setContentType("application/json");
		response.setStatus(HttpStatus.UNAUTHORIZED.value());
		OutputStream out = response.getOutputStream();
		ObjectMapper mapper = new ObjectMapper();
		mapper.writeValue(out, data);
		out.flush();
	}
}
