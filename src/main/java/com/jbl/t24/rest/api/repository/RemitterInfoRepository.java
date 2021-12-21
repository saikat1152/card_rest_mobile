package com.jbl.t24.rest.api.repository;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.web.bind.annotation.RequestParam;

import com.jbl.t24.rest.api.common.model.IResponseCountByDate;
import com.jbl.t24.rest.api.common.model.IResponseTxCountByDate;
import com.jbl.t24.rest.api.common.model.RemitterInfoFilter;
import com.jbl.t24.rest.api.model.RemitterInfo;

public interface RemitterInfoRepository extends JpaRepository<RemitterInfo, Integer> {

	RemitterInfo findByRemittanceUniqueId(String remittanceUniqueId);

	// Finding All number of transaction of every exchange house of a particular
	// date
//	@Query("SELECT u.exchangeHouseName as exchangeHouseName, COUNT(u.remittanceUniqueId) as numberOfTransaction FROM RemitterInfo u WHERE u.responseAt > ?1 AND u.status = 2 GROUP BY u.exchangeHouseName")
//	List<RemitterInfo[]> findByResponseAtAfter(@Param("responseAt") Timestamp responseAt);
	@Query("SELECT u.exchangeHouseName as exchangeHouseName, u.coveredAccount as coveredAccount,COUNT(u.remittanceUniqueId) as numberOfTransaction, SUM(u.amountInBDT) as amountInBDT "
			+ "FROM RemitterInfo u WHERE u.creditedDate = ?1 AND u.status = 2 GROUP BY u.coveredAccount, u.exchangeHouseName")
	List<IResponseTxCountByDate> findNumberOfTxAtDate(@Param("responseAt") LocalDate responseAt);

	// Finding the number of transaction of a exchange house at a particular date
	@Query("SELECT u.exchangeHouseName as exchangeHouseName, u.coveredAccount as coveredAccount, COUNT(u.remittanceUniqueId) as numberOfTransaction, SUM(u.amountInBDT) as amountInBDT "
			+ "FROM RemitterInfo u where u.creditedDate = ?1 and u.coveredAccount = ?2 GROUP BY u.coveredAccount, u.exchangeHouseName")
	List<IResponseCountByDate> findNumberOfTrByExchangeAndDateWise(@RequestParam(name = "credited_date") LocalDate creditedDate,
			@RequestParam(name = "covered_account") String coveredAccount);

	// Finding number of transaction for each exchange house at particular date for
	// a particular branch
//	@Query(value = "select bc as branchCode, r.exchange_house_name as exchangeHouseName, count(r.remittance_unique_id) "
//			+ "as numberOfTransaction "
//			+ "from remitter_info r, (select distinct s.branch_code as bc from remitter_info s where s.branch_code = ?2) "
//			+ "where r.response_at > ?1% group by r.exchange_house_name, bc", nativeQuery = true)
//	  List<IResponseCountByDate[]> findByDummy(@Param("response_at") Timestamp responseAt, @Param("response_at") String branchCode);

	@Query("SELECT u.exchangeHouseName as exchangeHouseName, u.coveredAccount as coveredAccount, COUNT(u.remittanceUniqueId) as numberOfTransaction, SUM(u.amountInBDT) as amountInBDT "
			+ "FROM RemitterInfo u where u.creditedDate = ?1 and u.branchCode = ?2 GROUP BY u.coveredAccount,u.exchangeHouseName")
	IResponseCountByDate findByBranchCodeAndDate(@Param("credited_date") LocalDate creditedDate,
			@Param("branch_code") String branchCode);

	@Query(value = "SELECT COUNT(remittanceUniqueId) FROM RemitterInfo where status = 2")
	public long getTotalSuccessTransaction();

	@Query(value = "SELECT SUM(amountInBDT) FROM RemitterInfo where status = 2")
	public double getTotalSuccessAmount();
	
	@Query(value = "SELECT remittanceUniqueId AS remittanceUniqueId,exchangeHouseName AS exchangeHouseName,ftRef AS ftRef,branchCode AS branchCode,amountInBDT AS amountInBDT,creditedDate AS creditedDate FROM RemitterInfo where status = 2 AND coveredAccount = ?1 AND creditedDate =?2")
	List<RemitterInfoFilter> findByCoveredAccountAndCreditedDate(
			@RequestParam(name = "covered_account") String coveredAccount,
			@RequestParam(name = "credited_date") LocalDate creditedDate);
	
	@Query(value = "SELECT remittanceUniqueId AS remittanceUniqueId,exchangeHouseName AS exchangeHouseName,ftRef AS ftRef,branchCode AS branchCode,amountInBDT AS amountInBDT,creditedDate AS creditedDate FROM RemitterInfo where status = 2 AND branchCode = ?1 AND creditedDate =?2")
	List<RemitterInfoFilter> findByBranchCodeAndCreditedDate(
			@RequestParam(name = "branch_code") String branchCode,
			@RequestParam(name = "credited_date") LocalDate creditedDate);
	
	@Query(value = "SELECT remittanceUniqueId AS remittanceUniqueId,exchangeHouseName AS exchangeHouseName,ftRef AS ftRef,branchCode AS branchCode,amountInBDT AS amountInBDT,creditedDate AS creditedDate FROM RemitterInfo where status = 2 AND creditedDate =?1")
	List<RemitterInfoFilter> findByCreditedDate(
			@RequestParam(name = "credited_date") LocalDate creditedDate);
}
