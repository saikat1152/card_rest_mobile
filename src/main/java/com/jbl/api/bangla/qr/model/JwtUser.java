package com.jbl.api.bangla.qr.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class JwtUser {

	private static final long serialVersionUID = 5926468583005150707L;

	private long jwtUserId;

	private String username;

	private String password;

	private String basicToken;

	private Boolean status;

	private String whitelistIp;

	private Company company;

	public long getJwtUserId() {
		return jwtUserId;
	}

	public void setJwtUserId(long jwtUserId) {
		this.jwtUserId = jwtUserId;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getBasicToken() {
		return basicToken;
	}

	public void setBasicToken(String basicToken) {
		this.basicToken = basicToken;
	}

	public Boolean getStatus() {
		return status;
	}

	public void setStatus(Boolean status) {
		this.status = status;
	}

	public String getWhitelistIp() {
		return whitelistIp;
	}

	public void setWhitelistIp(String whitelistIp) {
		this.whitelistIp = whitelistIp;
	}

	public Company getCompany() {
		return company;
	}

	public void setCompany(Company company) {
		this.company = company;
	}

}
