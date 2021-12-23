package com.jbl.t24.rest.api.controller;

import java.sql.Timestamp;
import java.util.Collection;
import java.util.Objects;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.jbl.t24.rest.api.common.model.ApiToken;
import com.jbl.t24.rest.api.common.model.JwtErrorResponse;
import com.jbl.t24.rest.api.common.model.JwtResponse;
import com.jbl.t24.rest.api.config.JwtTokenUtil;
import com.jbl.t24.rest.api.enums.ResponseStatus;
import com.jbl.t24.rest.api.model.ApiLog;
import com.jbl.t24.rest.api.model.JwtUser;
import com.jbl.t24.rest.api.service.ApiLogService;
import com.jbl.t24.rest.api.service.JwtUserService;

@RestController
@CrossOrigin
public class JwtAuthenticationController {

	@Autowired
	private AuthenticationManager authenticationManager;

	@Autowired
	private UserDetailsService jwtInMemoryUserDetailsService;

	@Autowired
	private JwtTokenUtil jwtTokenUtil;

	@Autowired
	private JwtUserService jwtUserService;

	@Autowired
	private ApiLogService apiLogService;

	@SuppressWarnings("unlikely-arg-type")
	@RequestMapping(value = "/mobile/token", method = RequestMethod.POST)
	public ResponseEntity<?> createAuthenticationToken(@RequestBody ApiToken apiToken,
			HttpServletRequest httpServletRequest) throws Exception {

		// validate input field first

		String grant_type = apiToken.getJbl_core_api_grant_type();
		String userName = apiToken.getJbl_core_api_username();
		String password = apiToken.getJbl_core_api_password();

		// get remote IP address

		String remoteAddr = httpServletRequest.getHeader("X-FORWARDED-FOR");
		if (remoteAddr == null) {
			remoteAddr = httpServletRequest.getRemoteAddr();
		}

		// save log data

		JSONObject jsonObject = new JSONObject();
		jsonObject.put("username", userName);
		jsonObject.put("grant_type", grant_type);

		String protocol = httpServletRequest.getProtocol();
		String uri = UriComponentsBuilder.fromHttpRequest(new ServletServerHttpRequest(httpServletRequest)).build()
				.toUriString();
		String host = httpServletRequest.getRemoteHost();

		ApiLog apiLog = new ApiLog();
		apiLog.setProtocol(protocol);
		apiLog.setIp(remoteAddr);
		apiLog.setUri(uri);
		apiLog.setHostName(host);
		apiLog.setHttpRequest(jsonObject.toString());
		apiLog.setRequestAt(new Timestamp(System.currentTimeMillis()));

		// check required value

		Objects.requireNonNull(grant_type);
		Objects.requireNonNull(userName);
		Objects.requireNonNull(password);

		ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();

		// check request IP address is authorize or not

		boolean status = this.checkRequestIP(userName, remoteAddr);
		if (!status) {
			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST,
					ResponseStatus.FOURZ17.getText(), ResponseStatus.FOURZ17.getValue());
			this.updateInfo(apiLog, ow.writeValueAsString(jwtErrorResponse));
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
		}

		// validate authorization header first

		String basicToken = null;
		final String requestTokenHeader = httpServletRequest.getHeader("Authorization");
		if (requestTokenHeader != null && requestTokenHeader.startsWith("Basic ")) {
			basicToken = requestTokenHeader.substring(6);
			JwtUser jwtUser = jwtUserService.findByUserName(userName);
			if (jwtUser != null && !basicToken.equals(jwtUser.getBasic_token())) {
				JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST,
						ResponseStatus.FOURZ6.getText(), ResponseStatus.FOURZ6.getValue());
				this.updateInfo(apiLog, ow.writeValueAsString(jwtErrorResponse));
				return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
			}
		} else {
			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST,
					ResponseStatus.FOURZ0.getText(), ResponseStatus.FOURZ0.getValue());
			this.updateInfo(apiLog, ow.writeValueAsString(jwtErrorResponse));
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
		}

		// validate grant_type
		if (!grant_type.equals("authorizeme")) {
			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST,
					ResponseStatus.FOURZ0.getText(), ResponseStatus.FOURZ0.getValue());
			this.updateInfo(apiLog, ow.writeValueAsString(jwtErrorResponse));
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
		}

		// authenticate(userName, password);
		authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(userName, password));

		final UserDetails userDetails = jwtInMemoryUserDetailsService.loadUserByUsername(userName);

		// Check this APP resource(MOBILEAPPS) assign to this user

		boolean resourcePermission = false;
		Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();
		for (GrantedAuthority grantedAuthority : authorities) {
			String thisAppAuthority = Integer.toString("MOBILEAPPS".hashCode());
			if (thisAppAuthority.equals(grantedAuthority.getAuthority())) {
				resourcePermission = true;
				break;
			}
		}
		if (!resourcePermission) {
			JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST,
					ResponseStatus.FOURZ22.getText(), ResponseStatus.FOURZ22.getValue());
			this.updateInfo(apiLog, ow.writeValueAsString(jwtErrorResponse));
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
		}

		// Generate token and return success data

		final String token = jwtTokenUtil.generateToken(userDetails);
		JwtResponse jwtResponse = new JwtResponse(token, JwtTokenUtil.JWT_TOKEN_VALIDITY, "n/a", userName, userName,
				jwtTokenUtil.getIssuedAtDateFromToken(token), jwtTokenUtil.getExpirationDateFromToken(token));
		this.updateInfo(apiLog, ow.writeValueAsString(jwtResponse));
		return ResponseEntity.status(HttpStatus.OK).body(jwtResponse);
	}

	public boolean checkRequestIP(String username, String remoteAddr) {
		try {
			JwtUser jwtUser = jwtUserService.findByUserName(username);
			String allowIP = jwtUser.getWhitelistIp().trim();
			String[] spiltData = allowIP.split(",");

			String[] splitRemoteAddrs = remoteAddr.split(",");

			for (String remoteIpValue : splitRemoteAddrs) {
				for (String ipValue : spiltData) {
					remoteIpValue = remoteIpValue.trim();
					if (remoteIpValue.equals(ipValue)) {
						return true;
					}
				}
			}
			return false;
		} catch (Exception e) {
			System.out.println(e);
		}
		return false;
	}

	public void updateInfo(ApiLog apiLog, String responseStr) {
		apiLog.setResponseAt(new Timestamp(System.currentTimeMillis()));
		apiLog.setHttpResponse(responseStr);
		apiLogService.save(apiLog);
	}

}
