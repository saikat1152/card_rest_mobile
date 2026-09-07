package com.jbl.api.bangla.qr.custom.helper;

import java.sql.Timestamp;
import java.text.ParseException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.jbl.api.bangla.qr.enums.ResponseStatus;

public class CustomHelper {

	public LocalDateTime getDateTimeFromOfsResponse(String ofsResponse) throws ParseException {
		int indexOfDateTime = ofsResponse.indexOf("DATE.TIME:1:1=") + 14;
		String dateStr = ofsResponse.substring(indexOfDateTime, indexOfDateTime + 10);
		DateTimeFormatter df = DateTimeFormatter.ofPattern("yyMMddHHmm");
		LocalDateTime outputDate = LocalDateTime.parse(dateStr, df);
		return outputDate;
	}

	// For "KEY=VALUE:seq:seq" style OFS fields (e.g. FUNDS.TRANSFER), where the
	// DATE.TIME value (yyMMddHHmm, e.g. 2609061603) has already been extracted.
	public Timestamp parseCbsHittingTimeStamp(String dateTimeValue) {
		DateTimeFormatter df = DateTimeFormatter.ofPattern("yyMMddHHmm");
		LocalDateTime outputDate = LocalDateTime.parse(dateTimeValue, df);
		return Timestamp.valueOf(outputDate);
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
