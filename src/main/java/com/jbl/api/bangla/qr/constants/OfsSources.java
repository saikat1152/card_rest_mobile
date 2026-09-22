package com.jbl.api.bangla.qr.constants;

public class OfsSources {

    public static final String banglaQrFtOfsReq = "FUNDS.TRANSFER," +
            "CARD.INPUT/I/PROCESS//0" +
            ",BD0010888" + //branch_code + company_code
            ",,AT.UNIQUE.ID=%s" + //unique_ref_number
            ",TRANSACTION.TYPE=" + TransactionTypes.ACCI+ //transaction_type
            ",DEBIT.ACCT.NO=%s" + //debit_account_no
            ",CREDIT.ACCT.NO=%s" + //credit_account_no
            ",DEBIT.AMOUNT=%s" + //debit_amount
            ",DEBIT.CURRENCY=BDT" + //debit_currency --> it is fixed --> BDT
            ",ORDERING.BANK=JBL" +
            ",FT.CR.DETAILS=%s" +
            ",FT.DR.DETAILS=%s" ;


            public static final String banglaQrFtEnq = "ENQUIRY.SELECT,,,E.JBL.MOB.FR.TRN.LIST"
            +",@ID:EQ=%s" //unique_ref_number
            ;

}



