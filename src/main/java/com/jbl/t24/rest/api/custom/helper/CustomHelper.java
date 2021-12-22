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
}
