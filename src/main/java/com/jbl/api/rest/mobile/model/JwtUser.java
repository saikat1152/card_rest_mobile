package com.jbl.api.rest.mobile.model;

import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.Table;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "jwt_user")
@Setter
@Getter
public class JwtUser {

	private static final long serialVersionUID = 5926468583005150707L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "jwt_user_id", unique = true, nullable = false)
	private long jwtUserId;
	@Column(unique = true)
	private String username;

	private String password;

	private String basic_token;

	private Boolean status;

	@Column(name = "whitelist_ip", length = 255)
	private String whitelistIp;

	@ManyToMany(fetch = FetchType.EAGER, cascade = { CascadeType.PERSIST, CascadeType.MERGE, CascadeType.DETACH,
			CascadeType.REFRESH })
	@JoinTable(name = "jwtusers_resources", joinColumns = {
			@JoinColumn(name = "jwt_user_id", nullable = false) }, inverseJoinColumns = {
					@JoinColumn(name = "resource_id", nullable = false) })
	private List<Resource> resources;

}