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
@Table(name = "mob_request_logs")
@Setter
@Getter
public class MobRequestLog {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "request_id", unique = true, nullable = false)
	private int requestId;

	@Column(name = "jwt_user_name", length = 64)
	private String jwtUserName;

	@Column(name = "request_uri", length = 512)
	private String requestUri;

	@Column(name = "ofs_request", length = 1048)
	private String ofsRequest;

	@Column(name = "ofs_response", length = 2048)
	private String ofsResponse;

	@Column(name = "ip", length = 63)
	private String ip;

	@Column(name = "hostname", length = 127)
	private String hostName;

	@Column(name = "http_request", length = 1024)
	private String httpRequest;

	@Column(name = "http_response", columnDefinition = "clob check (http_response IS JSON)")
	private String httpResponse;

	@CreationTimestamp
	@Column(name = "request_at", columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP", updatable = false)
	private Timestamp requestAt;

	@Column(name = "response_at", columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP", updatable = true)
	private Timestamp responseAt;
}
