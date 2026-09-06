package com.jbl.api.bangla.qr.model.dto;

import java.sql.Timestamp;
import org.springframework.http.HttpStatus;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@ToString
@SuperBuilder
public class FtTxResponse {
	
    private HttpStatus status;
	private String message;
	private int responseCode;
	private String uniqueEft;
	private String ftRef;
	private String additionalInfo;
    
    @JsonFormat(pattern = "E, dd MMM Y HH:mm:ss z", timezone = "GMT+06")
	private Timestamp timestamp;

	@JsonFormat(pattern = "E, dd MMM Y HH:mm:ss z", timezone = "GMT+06")
	private Timestamp reverseTimestamp;

}
