package com.jbl.api.rest.mobile.custom.helper;

import java.text.ParseException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.jbl.api.rest.mobile.enums.ResponseStatus;

public class CustomHelper {

	public LocalDateTime getDateTimeFromOfsResponse(String ofsResponse) throws ParseException {
		int indexOfDateTime = ofsResponse.indexOf("DATE.TIME:1:1=") + 14;
		String dateStr = ofsResponse.substring(indexOfDateTime, indexOfDateTime + 10);
		DateTimeFormatter df = DateTimeFormatter.ofPattern("yyMMddHHmm");
		LocalDateTime outputDate = LocalDateTime.parse(dateStr, df);
		return outputDate;
	}

	public String getResponseTextByValue(int value) {
		for (ResponseStatus rs : ResponseStatus.values()) {
			if (rs.getValue() == value) {
				return rs.getText();
			}
		}
		return null;
	}

}
