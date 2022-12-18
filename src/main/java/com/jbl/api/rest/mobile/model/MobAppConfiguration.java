package com.jbl.api.rest.mobile.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.envers.Audited;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "mob_app_configuration")
@Audited
@Setter
@Getter
public class MobAppConfiguration {

	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "config_id", unique = true, nullable = false)
	private int configId;

	@Column(name = "module_name", length = 63, unique = true, nullable = false)
	private String moduleName;

	@Column(name = "module_code", length = 63)
	private String moduleCode;

	@Column(name = "max_amount_per_transaction", columnDefinition = "Decimal(7,2) default 0.00")
	private double maxAmountPerTransaction;

	@Column(name = "max_no_of_retry_per_transaction", length = 3, columnDefinition = "int default 0")
	private int maxNoOfRetryPerTransaction;

	@Column(name = "max_debit_transaction_per_day", length = 2, columnDefinition = "int default 0")
	private int maxDebitTransactionPerDay;

	@Column(name = "total_transaction_debit_amount_per_day", columnDefinition = "Decimal(7,2) default 0.00")
	private double totalTransactionDebitAmountPerDay;

	@Column(name = "max_credit_transaction_per_day", length = 2, columnDefinition = "int default 0")
	private int maxCreditTransactionPerDay;

	@Column(name = "total_transaction_credit_amount_per_day", columnDefinition = "Decimal(7,2) default 0.00")
	private double totalTransactionCreditAmountPerDay;
}
