package com.jbl.t24.rest.api.controller;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jbl.t24.rest.api.common.model.AllSuccessCount;
import com.jbl.t24.rest.api.common.model.IResponseCountByDate;
import com.jbl.t24.rest.api.common.model.IResponseTxCountByDate;
import com.jbl.t24.rest.api.common.model.RemitterInfoFilter;
import com.jbl.t24.rest.api.service.RemitterInfoService;

@RestController
@RequestMapping("/rest-report")
public class RestReportController {

	@Autowired
	RemitterInfoService remitterInfoService;

	@RequestMapping(value = "/all-success", method = RequestMethod.GET)
	public ResponseEntity<?> allSuccessCount() {
		AllSuccessCount allSuccessCount = new AllSuccessCount(remitterInfoService.getTotalSuccessTransaction(), remitterInfoService.getTotalSuccessAmount());
		return ResponseEntity.status(HttpStatus.OK).body(allSuccessCount);
	}

	@GetMapping("/all-exchange")
	public List<IResponseTxCountByDate> getAllByDate(@RequestParam String creditedDate) throws Exception {
		LocalDate date = LocalDate.parse(creditedDate);
		return remitterInfoService.findNumberOfTxAtDate(date);
	}

	@GetMapping("/exchangewise")
	public List<IResponseCountByDate> getExchangeWiseDate(@RequestParam String creditedDate,
			@RequestParam String coveredAccount) throws Exception {
		LocalDate date = LocalDate.parse(creditedDate);		
		return remitterInfoService.findNumberOfTrByExchangeAndDateWise(date, coveredAccount);
	}

	/*
	 * @GetMapping("branchwise-date") public List<RemitterInfo>
	 * branchWiseDate(@RequestParam String responseAt, @RequestParam String
	 * branchCode) { return
	 * remitterInfoService.findNumberOfTrByBrCodeAndDate(responseAt, branchCode); }
	 */

	@GetMapping("/branchwise")
	public IResponseCountByDate getByBranchCodeAndDate(@RequestParam(name = "creditedDate") String creditedDate,
			@RequestParam(name = "branchCode") String branchCode) throws Exception {
		LocalDate date = LocalDate.parse(creditedDate);
		return remitterInfoService.findByBranchCodeAndDate(date, branchCode);
	}
	
	@GetMapping("/details/exchangewise")
	public List<RemitterInfoFilter> getDetailsDataExchangeWise(@RequestParam(name = "coveredAccount") String coveredAccount, @RequestParam(name = "creditedDate") String creditedDate){
		LocalDate date = LocalDate.parse(creditedDate);
		return remitterInfoService.findByCoveredAccountAndCreditedDate(coveredAccount, date);
	} 
	
	@GetMapping("/details/branchwise")
	public List<RemitterInfoFilter> getDetailsDataBranchWise(@RequestParam(name = "branchCode") String branchCode, @RequestParam(name = "creditedDate") String creditedDate){
		LocalDate date = LocalDate.parse(creditedDate);
		return remitterInfoService.findByBranchCodeAndCreditedDate(branchCode, date);
	} 
	
	@GetMapping("/details/all")
	public List<RemitterInfoFilter> getDetailsDataAll(@RequestParam(name = "creditedDate") String creditedDate){
		LocalDate date = LocalDate.parse(creditedDate);
		return remitterInfoService.findByCreditedDate(date);
	} 

}
