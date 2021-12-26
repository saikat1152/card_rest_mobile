package com.jbl.t24.rest.api.common.model;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.Date;

import org.springframework.http.HttpStatus;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FtResponse {
	private HttpStatus status;
	private String message;
	private int responseCode;
	private String transactionUniqueId;
	private String ftRef;
	private LocalDate creditedDate;
	private String additionalInfo;
	@JsonFormat(pattern = "E, DD MMM Y HH:mm:ss z", timezone = "GMT+06")
	private Timestamp timestamp = new Timestamp(new Date().getTime());
}
