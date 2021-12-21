package com.jbl.t24.rest.api.custom.helper;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Date;

public class CustomHelper {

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
