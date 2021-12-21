package com.jbl.t24.rest.api.common.model;

public class AllSuccessCount {

	public long totalTransaction;
	public double totalAmount;

	public AllSuccessCount(long totalTransaction, double totalAmount) {
		this.totalTransaction = totalTransaction;
		this.totalAmount = totalAmount;
	}

	public long getTotalTransaction() {
		return totalTransaction;
	}

	public void setTotalTransaction(long totalTransaction) {
		this.totalTransaction = totalTransaction;
	}

	public double getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(double totalAmount) {
		this.totalAmount = totalAmount;
	}

}
