package com.jbl.api.rest.mobile.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.jbl.api.rest.mobile.model.MobFtInfo;

@Repository
public interface MobFtInfoRepo extends JpaRepository<MobFtInfo, Integer> {

	MobFtInfo findByTransactionUniqueId(String transactionUniqueId);

	@Query(value = "SELECT COUNT(*) FROM mob_ft_info WHERE credited_date LIKE ?1% AND debit_account = ?2 AND status = 2", nativeQuery = true)
	int findTodayDebitTransaction(String todayDate, String debitAccNo);

	@Query(value = "SELECT Coalesce(SUM(amount),0) FROM mob_ft_info WHERE credited_date LIKE ?1% AND debit_account = ?2 AND status = 2", nativeQuery = true)
	long findTodayDebitTransactionAmount(String todayDate, String debitAccNo);

	@Query(value = "SELECT COUNT(*) FROM mob_ft_info WHERE credited_date LIKE ?1% AND debit_account = ?2 AND credit_account = ?3 AND status = 2", nativeQuery = true)
	int findTodayCreditTransaction(String todayDate, String debitAccNo, String creditAccNo);

	@Query(value = "SELECT Coalesce(SUM(amount),0) FROM mob_ft_info WHERE credited_date LIKE ?1% AND credit_account = ?2 AND status = 2", nativeQuery = true)
	long findTodayCreditTransactionAmount(String todayDate, String creditAccNo);
}
