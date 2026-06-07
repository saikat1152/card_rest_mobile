package com.jbl.api.rest.mobile.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "card_info_enq")
@Getter
@Setter
public class CardEnqInfo {

    private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "card_request_id", unique = true, nullable = false)
	private int cardRequestId;

	@Column(name = "jwt_user_name", length = 64)
	private String jwtUserName;

	@Column(name = "card_no", length = 20)
	private String cardNo;

	@Column(name = "ofs_request", length = 1048)
	private String ofsRequest;

	@Column(name = "ofs_response", length = 2048)
	private String ofsResponse;

	@Column(name = "ip", length = 63)
	private String ip;

	@Column(name = "hostname", length = 127)
	private String hostName;

	@Column(name = "card_status", length = 2)
	private int cardStatus;

	@Column(name = "sent_response", length = 4000)
	private String sentResponse;
	
	// @CreationTimestamp
	// @Column(name = "request_at", columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP", updatable = false)
	// private Timestamp requestAt;

	// @Column(name = "response_at", columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP", updatable = true)
	// private Timestamp responseAt;

}
