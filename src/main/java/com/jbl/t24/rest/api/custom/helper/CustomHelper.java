package com.jbl.t24.rest.api.custom.helper;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;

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

	public LocalDateTime getDateTimeFromOfsResponse(String ofsResponse) throws ParseException {
		int indexOfDateTime = ofsResponse.indexOf("DATE.TIME=") + 10;
		String dateStr = ofsResponse.substring(indexOfDateTime, indexOfDateTime + 10);
		DateTimeFormatter df = DateTimeFormatter.ofPattern("yyMMddHHmm");
		LocalDateTime outputDate = LocalDateTime.parse(dateStr, df);
		return outputDate;
	}
	


}
