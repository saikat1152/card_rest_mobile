package com.jbl.t24.rest.api.model;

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

@Entity
@Table(name = "resources")
public class Resource {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "resource_id", unique = true, nullable = false)
	private int resourceId;

	private String resourceName;

	private String subLink;

	@ManyToMany(fetch = FetchType.EAGER, cascade = { CascadeType.PERSIST, CascadeType.MERGE, CascadeType.DETACH,
			CascadeType.REFRESH })
	@JoinTable(name = "jwtusers_resources", joinColumns = {
			@JoinColumn(name = "resource_id", nullable = false) }, inverseJoinColumns = {
					@JoinColumn(name = "jwt_user_id", nullable = false) })
	private List<JwtUser> jwtUsers;

	public int getResourceId() {
		return resourceId;
	}

	public void setResourceId(int resourceId) {
		this.resourceId = resourceId;
	}

	public String getResourceName() {
		return resourceName;
	}

	public void setResourceName(String resourceName) {
		this.resourceName = resourceName;
	}

	public String getSubLink() {
		return subLink;
	}

	public void setSubLink(String subLink) {
		this.subLink = subLink;
	}

	public List<JwtUser> getJwtUsers() {
		return jwtUsers;
	}

	public void setJwtUsers(List<JwtUser> jwtUsers) {
		this.jwtUsers = jwtUsers;
	}

}
