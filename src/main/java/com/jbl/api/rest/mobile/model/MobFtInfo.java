package com.jbl.api.rest.mobile.model;

import java.sql.Timestamp;
import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.envers.Audited;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "mob_ft_info")
@Audited
@Getter
@Setter
public class MobFtInfo {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "mob_in_id", unique = true, nullable = false)
	private int mobFtInfoId;

	@NotBlank(message = "uniqueFtId is Blank")
	// @Pattern(regexp = "^(EFT)[0-9]{13}$", message = "Narrative Length Not Valid")
	@Column(name = "transaction_unique_id", unique = true, nullable = false, length = 40)
	private String transactionUniqueId;

	@NotBlank(message = "uniqueFtId is Blank")
	// @Pattern(regexp = "^(EFT)[0-9]{13}$", message = "Narrative Length Not Valid")
	@Column(name = "transaction_id", nullable = false, length = 64)
	private String transactionId;

	@Column(name = "debit_account", length = 63)
	private String debitAccNo;

	@Column(name = "debit_branch_code", length = 63)
	private String debitBranchCode;

	@Column(name = "credit_account", length = 23)
	private String creditAccNo;

	@Column(name = "credit_branch_code", length = 23)
	private String creditBranchCode;

	@NotNull(message = "Amount is Missing")
	@Column(name = "amount", length = 23)
	private Double amount;

	@Column(name = "income_amount", length = 23)
	private Double incomeAmount;

	@Column(name = "vat_amount", length = 23)
	private Double vatAmount;

	@Column(name = "currency", length = 5)
	private String currency;

	@Column(name = "ft_dr_details", length = 100)
	private String ftDrDetails;

	@Column(name = "ft_cr_details", length = 100)
	private String ftCrDetails;

	@Column(name = "purpose", length = 35)
	private String purpose;

	@Column(name = "details", length = 100)
	private String details;

	@Column(name = "ft_type", length = 24)
	private String ftType;

	@Column(name = "ofs_request", length = 1048)
	private String ofsRequest;

	@Column(name = "ofs_response", length = 2048)
	private String ofsResponse;

	@Column(name = "status", length = 2)
	private int status;

	@Column(name = "ip", length = 63)
	private String ip;

	@Column(name = "hostname", length = 127)
	private String hostName;

	@Column(name = "ft_ref", length = 127)
	private String ftRef;

	@Column(name = "credited_date")
	private LocalDateTime creditedDate;

	@CreationTimestamp
	@Column(name = "request_at", columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP", updatable = false)
	private Timestamp requestAt;

	@Column(name = "response_at", columnDefinition = "TIMESTAMP", updatable = true)
	private Timestamp responseAt;

	@Column(name = "http_request", columnDefinition = "clob check (http_request IS JSON)")
	private String httpRequest;

	@Column(name = "http_response", columnDefinition = "clob check (http_response IS JSON)")
	private String httpResponse;
}
