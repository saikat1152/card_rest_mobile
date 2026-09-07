package com.jbl.api.bangla.qr.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.servlet.http.HttpServletRequest;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.http.server.ServletServerHttpRequest;

import com.jbl.api.bangla.qr.common.model.ApiToken;
import com.jbl.api.bangla.qr.common.model.JwtErrorResponse;
import com.jbl.api.bangla.qr.common.model.JwtResponse;
import com.jbl.api.bangla.qr.config.JwtTokenUtil;
import com.jbl.api.bangla.qr.enums.ResponseStatus;
import com.jbl.api.bangla.qr.model.JwtUser;
import com.jbl.api.bangla.qr.service.JwtUserService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;



@RestController
@CrossOrigin
public class JwtAuthenticationController {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationController.class);
    private static final Logger apiLogger = LoggerFactory.getLogger("api_token");

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService jwtInMemoryUserDetailsService;
    private final JwtUserService jwtUserService;
    private final JwtTokenUtil jwtTokenUtil;

    private final ConcurrentHashMap<String, String> tokenCache = new ConcurrentHashMap<>();

    @Autowired
    public JwtAuthenticationController(
            AuthenticationManager authenticationManager,
            UserDetailsService jwtInMemoryUserDetailsService,
            JwtUserService jwtUserService,
            JwtTokenUtil jwtTokenUtil) {
        this.authenticationManager = authenticationManager;
        this.jwtInMemoryUserDetailsService = jwtInMemoryUserDetailsService;
        this.jwtUserService = jwtUserService;
        this.jwtTokenUtil = jwtTokenUtil;
    }

    @RequestMapping(value = "/api/token", method = RequestMethod.POST)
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

        // save log data using DB-friendly dedicated logger
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("username", userName);
        jsonObject.put("grant_type", grant_type);
        jsonObject.put("remote_ip", remoteAddr);
        
        apiLogger.info(jsonObject.toString());

        String uri = UriComponentsBuilder.fromHttpRequest(new ServletServerHttpRequest(httpServletRequest)).build().toUriString();
        String protocol = httpServletRequest.getProtocol();
        String host = httpServletRequest.getRemoteHost();

        // check required value
        Objects.requireNonNull(grant_type);
        Objects.requireNonNull(userName);
        Objects.requireNonNull(password);

        // check request IP address is authorize or not
        boolean status = this.checkRequestIP(userName, remoteAddr);
        if (!status) {
            JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST, ResponseStatus.FOURZ17.getText(), ResponseStatus.FOURZ17.getValue());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
        }

        // validate authorization header first
        String basicToken = null;
        final String requestTokenHeader = httpServletRequest.getHeader("Authorization");
        if (requestTokenHeader != null && requestTokenHeader.startsWith("Basic ")) {
            basicToken = requestTokenHeader.substring(6);
            JwtUser jwtUser = jwtUserService.findByUserName(userName);
            if (jwtUser == null) {
                JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST, ResponseStatus.FOURZ1.getText(), ResponseStatus.FOURZ1.getValue());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
            }

            String companyName = jwtUser.getCompany() != null ? jwtUser.getCompany().getCompanyName() : "";
            if (!companyName.equals("api-bridge")) {
                JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST, ResponseStatus.FOURZ22.getText(), ResponseStatus.FOURZ22.getValue());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
            }
            if (!basicToken.equals(jwtUser.getBasicToken())) {
                JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST, ResponseStatus.FOURZ6.getText(), ResponseStatus.FOURZ6.getValue());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
            }
        } else {
            JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST, ResponseStatus.FOURZ0.getText(), ResponseStatus.FOURZ0.getValue());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
        }

        // validate grant_type
        if (!grant_type.equals("password")) {
            JwtErrorResponse jwtErrorResponse = new JwtErrorResponse(HttpStatus.BAD_REQUEST, ResponseStatus.FOURZ0.getText(), ResponseStatus.FOURZ0.getValue());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(jwtErrorResponse);
        }

        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(userName, password));

        final UserDetails userDetails = jwtInMemoryUserDetailsService.loadUserByUsername(userName);

        String existingToken = tokenCache.get(userName);
        String token = "";

        try {
            if (existingToken != null && !jwtTokenUtil.isTokenExpired(existingToken)) {
                token = existingToken;
            } else {
                token = jwtTokenUtil.generateToken(userDetails);
                tokenCache.put(userName, token);
            }
        } catch (ExpiredJwtException e) {
            token = jwtTokenUtil.generateToken(userDetails);
            tokenCache.put(userName, token);
        }

        JwtResponse jwtResponse = new JwtResponse(token, JwtTokenUtil.JWT_TOKEN_VALIDITY, token, userName, userName,
                jwtTokenUtil.getIssuedAtDateFromToken(token), jwtTokenUtil.getExpirationDateFromToken(token));

        return ResponseEntity.status(HttpStatus.OK).body(jwtResponse);
    }

    @RequestMapping(value = "/refreshtoken", method = RequestMethod.GET)
    public ResponseEntity<?> refreshtoken(HttpServletRequest request) throws Exception {
        Claims claims = (Claims) request.getAttribute("claims");
        Map<String, Object> expectedMap = new HashMap<>(claims);
        String token = jwtTokenUtil.doGenerateRefreshToken(expectedMap, expectedMap.get("sub").toString());

        String userName = jwtTokenUtil.getUsernameFromToken(token);

        JwtResponse jwtResponse = new JwtResponse(token, JwtTokenUtil.JWT_TOKEN_VALIDITY, token, userName, userName,
                jwtTokenUtil.getIssuedAtDateFromToken(token), jwtTokenUtil.getExpirationDateFromToken(token));

        return ResponseEntity.ok(jwtResponse);
    }

    private boolean checkRequestIP(String username, String remoteAddr) {
        try {
            JwtUser jwtUser = jwtUserService.findByUserName(username);
            if (jwtUser == null || jwtUser.getWhitelistIp() == null) {
                return false;
            }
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
            logger.error("Error validating IP address: ", e);
        }
        return false;
    }
}
