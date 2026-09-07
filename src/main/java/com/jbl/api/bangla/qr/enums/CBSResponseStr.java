package com.jbl.api.bangla.qr.enums;

public enum CBSResponseStr {

	alreadySuccessDuplicate("ALREADY.SUCCESS.DUPLICATE.AT.UNIQUE.ID"), 
	failedDuplicate("FAILED.DUPLICATE.AT.UNIQUE.ID"),
	debitAccountMissing("DEBIT.ACCT.NO:1:1=MISSING ACCOUNT - RECORD"),
	creditAccountMissing("CREDIT.ACCT.NO:1:1=MISSING ACCOUNT - RECORD"),
	debitAccountLessBalance("POSITION.TYPE:1:1=WITHDRAWL MAKES A/C BAL LESS THAN MIN BAL"),
	lockedAmountBalance("Balance will fall below Locked"), 
	customDebitAccountMissing("CUSTOM.DEBIT.ACCOUNT.MISSING"),
	customCreditAccountMissing("CUSTOM.CREDIT.ACCOUNT.MISSING"),
	customDebitAccountCoCodeMissing("CUSTOM.DEBIT.CO.CODE.MISSING"),
	customCreditAccountCoCodeMissing("CUSTOM.CREDIT.CO.CODE.MISSING"),
	customDebitAccountCategoryInvalid("CUSTOM.INVALID.CATEGORY.DEBIT.ACCOUNT"),
	customCreditAccountCategoryInvalid("CUSTOM.INVALID.CATEGORY.CREDIT.ACCOUNT"),
	cbsCredentialIssue("SECURITY VIOLATION DURING SIGN ON PROCESS"),
	enqAccountNotFound("No records were found that matched the selection criteria"),
	customAccountCoCodeInvalid("CUSTOM.ACCOUNT.CO.CODE.INVALID"),
	customAccountCurrencyInvalid("CUSTOM.ACCOUNT.CURRENCY.INVALID"),
	customAccountMarkerInvalid("CUSTOM.ACCOUNT.MARKER.INVALID"),
	liveRecordNotChanged("EB-LIVE.RECORD.NOT.CHANGED"),
	customSameAccount("CUSTOM.SAME.ACCOUNT"),
	holdOverrideBalance("HOLD - OVERRIDE A/C BALANCE STILL LESS THAN MINIMUM BAL"),

	unauthorizedOverdraft("Unauthorised Overdraft"),
	postingRestriction("Posting Restriction"),
	valueAmountZero("VAL.AMOUNT.SHOULD.NOT.BE.ZERO"),
	invalidMinus("INVALID MINUS");

	private final String text;

	CBSResponseStr(String text) {
		this.text = text;
	}

	public String getText() {
		return text;
	}

}
