package com.jbl.api.bangla.qr.enums;

public enum ResponseStatus {

	TWOZ0(200, "Successfully Processed!"), 
	TWOZ1(201, "Transaction Failed!"),
	TWOZ2(202, "This Transaction Already Successful! Duplicate API Transaction Unique ID!"),
	TWOZ3(203, "Transaction Failed! Duplicate API Transaction Unique ID Error!"),
	TWOZ4(204, "A Request Is Already In Progress With This Unique ID! Please Try Again Later!"),

	FOURZ0(400, "Invalid Input Parameter Request!"), 
	FOURZ1(401, "Username or Password doesn't match!"),
	FOURZ2(402, "Authorization Key/Token Mismatch!"), 
	FOURZ3(403, "Token Expired!"),
	FOURZ4(404, "The TOKEN is not valid!"), 
	FOURZ5(405, "Method Not Allowed!"),
	FOURZ6(406, "Please check authorization header value! Missing value or Mismatch format!"),
	FOURZ7(407, "Credit A/C number mismatch or not found!"), 
	FOURZ8(408, "Credit A/C number can't be empty!"),
	FOURZ9(409, "Length Does Not Match! Please Check All Require Field Length!"),
	FOURZ10(410, "Debit A/C number missing or not found!"), 
	FOURZ11(411, "Debit A/C Branch Code Not Match!"),
	FOURZ12(412, "Account Length Does Not Match!"),
	FOURZ13(413, "Account Number is Not Found!"),
	FOURZ14(414, "Debit Account Does Not Have Minimum Balance!"),
	FOURZ15(415, "Unsupported Media Type/Wrong Input Parameter!"),
	FOURZ16(416, "Required Request Body is Missing!"),
	FOURZ17(417, "Request IP Address is Not Allowed For This User!"),
	FOURZ18(418, "Mandatory Field Can't be Empty or Null!"),
	FOURZ19(419, "User is Disabled! Contact With System Administrator!"),
	FOURZ20(420, "Credit Account Does Not Match With Given Branch Code!"),
	FOURZ21(421, "Mobile/NID Number Mismatch With Given Account!"),
	FOURZ22(422, "This User Don't Have Any Permission to Access this Application!"),
	FOURZ23(423, "Please Check Your Accept Currency & Try Again!"),
	FOURZ24(424, "Unauthorize/Invalid Debit Account Category!"),
	FOURZ25(425, "Unauthorize/Invalid Credit Account Category!"), 
	FOURZ26(426, "Per Transaction Amount Limit Exceed!"),
	FOURZ27(427, "Maximum Number of Retry Per Transaction Exceed!"),
	FOURZ28(428, "Maximum Total Number of Debit Transaction Per Day Exceed!"),
	FOURZ29(429, "Maximum Total Debit Amount Per Day Exceed!"),
	FOURZ30(430, "Maximum Total Number of Credit Transaction Per Day Exceed!"),
	FOURZ31(431, "Maximum Total Credit Amount Per Day Exceed!"),
	FOURZ32(432, "Account Number is Inactive!"),
	FOURZ33(433, "Account Has Posting Restriction!"),
	FOURZ34(434, "FT/Transaction Type Must Be a Valid One!"),
	FOURZ35(435, "Debit & Credit Account Can't Be Same!"),
	FOURZ36(436, "FT/TT Number Must Be a Valid One!"),
	FOURZ37(437, "Information Not Found!"),
	FOURZ38(438, "Unauthorized Overdraft!"),
	FOURZ39(439, "Amount Cannot Be Zero!"),
	FOURZ40(440, "Amount Cannot Be Negative!"),

	// String Parsing Error
	FOURZ41(441, "Response Data Parsing Error!"),
	FOURZ42(442, "CBS Transcational Error!"),

	FIVEZ0(500, "Internal Server Error!"),
	FIVEZ2(502, "REQUEST NOT VALID"),
	FIVEZ3(503, "Service Unavailable!"),
	FIVEZ4(504, "Response NONE Due to Unresponsive CBS!"),
	FIVEZ5(505, "TCC client exception.TOCF is unreachable"),
	FIVEZ6(506, "INVALID/ NO SIGN ON NAME SUPPLIED DURING SIGN ON PROCESS!"),

	FIVEZ8(508, "CBS ERROR::SECURITY VIOLATION DURING SIGN ON PROCESS"),
	FIVEZ27(527, "Cannot Do New CBS Transaction Beacause An Transaction Is On Already Processing!"),
	// FIVEZ28(528, "Resubmitted data mismatched"),
	// FIVEZ28(528, "Unexpect JDBC Error Occured!"),
	FIVEZ30(530, "Token Expired!"),

	FIVEZ99(599, "CBS Transaction Error");

	private final int value;
	private final String text;

	ResponseStatus(int value, String text) {
		this.value = value;
		this.text = text;
	}

	public int getValue() {
		return value;
	}

	public String getText() {
		return text;
	}

}
