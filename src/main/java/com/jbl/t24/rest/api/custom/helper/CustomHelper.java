package com.jbl.t24.rest.api.custom.helper;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;

import com.jbl.t24.rest.api.model.JwtUser;
import com.jbl.t24.rest.api.service.JwtUserService;

public class CustomHelper {

	@Autowired
	private JwtUserService jwtUserService;

	public LocalDate getDateFromFtRef(String ftRef) throws ParseException {

		String dateStr = ftRef.substring(2, 7);
		DateFormat fmt1 = new SimpleDateFormat("yyDDD");
		Date date = fmt1.parse(dateStr);
		DateFormat fmt2 = new SimpleDateFormat("yyyy-MM-dd");
		String output = fmt2.format(date);
		LocalDate outputDate = LocalDate.parse(output);

		return outputDate;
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

		}
		return false;
	}

}
