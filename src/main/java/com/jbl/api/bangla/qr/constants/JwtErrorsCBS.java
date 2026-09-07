package com.jbl.api.bangla.qr.constants;

import org.springframework.http.HttpStatus;

import com.jbl.api.bangla.qr.common.model.JwtErrorResponse;
import com.jbl.api.bangla.qr.enums.ResponseStatus;


public class JwtErrorsCBS {

	public static JwtErrorResponse getCbsJwtError(String responseData) {
		JwtErrorResponse jwtErrorResponse;
		switch (responseData) {
		case "400":
		case "401":
			jwtErrorResponse = new JwtErrorResponse(HttpStatus.OK, ResponseStatus.FIVEZ3.getText(),
					ResponseStatus.FIVEZ3.getValue());
			break;
		case "402":
			jwtErrorResponse = new JwtErrorResponse(HttpStatus.OK, ResponseStatus.FIVEZ2.getText(),
					ResponseStatus.FIVEZ2.getValue());
			break;
		case "403":
			jwtErrorResponse = new JwtErrorResponse(HttpStatus.OK, ResponseStatus.FIVEZ5.getText(),
					ResponseStatus.FIVEZ5.getValue());
			break;
		case "404":
			jwtErrorResponse = new JwtErrorResponse(HttpStatus.OK, ResponseStatus.FIVEZ4.getText(),
					ResponseStatus.FIVEZ4.getValue());
			break;
		case "405":
			jwtErrorResponse = new JwtErrorResponse(HttpStatus.OK, ResponseStatus.FOURZ32.getText(),
					ResponseStatus.FOURZ32.getValue());
			break;
		case "408":
			jwtErrorResponse = new JwtErrorResponse(HttpStatus.OK, ResponseStatus.FIVEZ8.getText(),
					ResponseStatus.FIVEZ8.getValue());
			break;
		default:
			jwtErrorResponse = new JwtErrorResponse(HttpStatus.OK, ResponseStatus.FIVEZ99.getText(),
					ResponseStatus.FIVEZ99.getValue());
		}
		return jwtErrorResponse;

	}

}
