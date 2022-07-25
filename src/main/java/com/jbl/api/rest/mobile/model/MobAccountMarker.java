package com.jbl.api.rest.mobile.model;

import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.envers.Audited;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "mob_account_markers")
@Audited
@Getter
@Setter
public class MobAccountMarker {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "marker_id", unique = true, nullable = false)
	private int markerId;

	@Column(name = "account_no", length = 32)
	private String accountNo;

	@Column(name = "branch_code", length = 16)
	private String branchCode;

	@Column(name = "marker_type", length = 4)
	private String markerType;

	@Column(name = "status")
	private boolean status = false;

	@Column(name = "ip", length = 63)
	private String ip;

	@Column(name = "hostname", length = 127)
	private String hostName;

	@Column(name = "ofs_request", length = 1048)
	private String ofsRequest;

	@Column(name = "ofs_response", length = 2048)
	private String ofsResponse;

	@CreationTimestamp
	@Column(name = "request_at", columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP", updatable = false)
	private Timestamp requestAt;

	@Column(name = "response_at", columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP", updatable = true)
	private Timestamp responseAt;

	@Column(name = "http_request", columnDefinition = "clob check (http_request IS JSON)")
	private String httpRequest;

	@Column(name = "http_response", columnDefinition = "clob check (http_response IS JSON)")
	private String httpResponse;
}
