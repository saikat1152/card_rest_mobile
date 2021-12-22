package com.jbl.t24.rest.api.model;

import java.sql.Timestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "account_info_request_mobile")
public class AccountInfoRequestMobile {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "request_id", unique = true, nullable = false)
	private int requestId;

	@Column(name = "jwt_user_name", length = 64)
	private String jwtUserName;

	@Column(name = "account_no", length = 24)
	private String accountNo;

	@Column(name = "mobile", length = 24)
	private String mobile;

	@Column(name = "nid", length = 24)
	private String nid;

	@Column(name = "status")
	private boolean status;

	@Column(name = "ofs_request", length = 1048)
	private String ofsRequest;

	@Column(name = "ofs_response", length = 2048)
	private String ofsResponse;

	@Column(name = "ip", length = 63)
	private String ip;

	@Column(name = "hostname", length = 127)
	private String hostName;

	@Column(name = "request_at", columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP", updatable = false)
	private Timestamp requestAt;

	@CreationTimestamp
	@Column(name = "response_at", columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP", updatable = true)
	private Timestamp responseAt;

	@Column(name = "http_request", columnDefinition = "clob check (http_request IS JSON)")
	private String httpRequest;

	@Column(name = "http_response", columnDefinition = "clob check (http_response IS JSON)")
	private String httpResponse;

	public int getRequestId() {
		return requestId;
	}

	public void setRequestId(int requestId) {
		this.requestId = requestId;
	}

	public String getJwtUserName() {
		return jwtUserName;
	}

	public void setJwtUserName(String jwtUserName) {
		this.jwtUserName = jwtUserName;
	}

	public String getAccountNo() {
		return accountNo;
	}

	public void setAccountNo(String accountNo) {
		this.accountNo = accountNo;
	}

	public String getMobile() {
		return mobile;
	}

	public void setMobile(String mobile) {
		this.mobile = mobile;
	}

	public String getNid() {
		return nid;
	}

	public void setNid(String nid) {
		this.nid = nid;
	}

	public boolean isStatus() {
		return status;
	}

	public void setStatus(boolean status) {
		this.status = status;
	}

	public String getOfsRequest() {
		return ofsRequest;
	}

	public void setOfsRequest(String ofsRequest) {
		this.ofsRequest = ofsRequest;
	}

	public String getOfsResponse() {
		return ofsResponse;
	}

	public void setOfsResponse(String ofsResponse) {
		this.ofsResponse = ofsResponse;
	}

	public String getIp() {
		return ip;
	}

	public void setIp(String ip) {
		this.ip = ip;
	}

	public String getHostName() {
		return hostName;
	}

	public void setHostName(String hostName) {
		this.hostName = hostName;
	}

	public Timestamp getRequestAt() {
		return requestAt;
	}

	public void setRequestAt(Timestamp requestAt) {
		this.requestAt = requestAt;
	}

	public Timestamp getResponseAt() {
		return responseAt;
	}

	public void setResponseAt(Timestamp responseAt) {
		this.responseAt = responseAt;
	}

	public String getHttpRequest() {
		return httpRequest;
	}

	public void setHttpRequest(String httpRequest) {
		this.httpRequest = httpRequest;
	}

	public String getHttpResponse() {
		return httpResponse;
	}

	public void setHttpResponse(String httpResponse) {
		this.httpResponse = httpResponse;
	}

}
