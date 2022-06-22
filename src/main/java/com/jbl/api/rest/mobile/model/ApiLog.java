package com.jbl.api.rest.mobile.model;

import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "apilogs")
@Setter
@Getter
public class ApiLog {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "logid", unique = true, nullable = false)
	private int logId;

	@Column(name = "protocol", length = 63)
	private String protocol;

	@Column(name = "ip", length = 63)
	private String ip;

	@Column(name = "uri", length = 127)
	private String uri;

	@Column(name = "hostname", length = 127)
	private String hostName;

	@Column(name = "http_request", columnDefinition = "JSON")
	private String httpRequest;

	@Column(name = "http_response", columnDefinition = "JSON")
	private String httpResponse;

	@CreationTimestamp
	@Column(name = "request_at", columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP", updatable = false)
	private Timestamp requestAt;

	@Column(name = "response_at", columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP", updatable = true)
	private Timestamp responseAt;
}
