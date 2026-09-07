package com.jbl.api.bangla.qr.service;

import com.jbl.api.bangla.qr.common.model.CardInfoNotFound;
import com.jbl.api.bangla.qr.common.model.CustomerDetailsBanglaQr;
import com.jbl.api.bangla.qr.common.model.AccountInfoNotFound;
import com.jbl.api.bangla.qr.enums.ResponseStatus;
import com.jbl.api.bangla.qr.tccUtility.TccUtility;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class QrCodeCustomerInfoService {

    @Autowired
    private TccUtility tccUtility;

    public ResponseEntity<?> getCardInfoValidationDetails(String accountNo) {
        try {
            String requestOFS = "ENQUIRY.SELECT,,,E.ACC.BR.MERCHANT,ACC.ID:EQ=" + accountNo;
            String responseData = tccUtility.sendRequest(requestOFS);

            if (responseData == null || responseData.isEmpty()) {
                return ResponseEntity.status(HttpStatus.OK).body(
                    new AccountInfoNotFound(ResponseStatus.FIVEZ0.getText(), ResponseStatus.FIVEZ0.getValue(), false)
                );
            }

            if (responseData.equals("400") || responseData.equals("401") || responseData.equals("402") || responseData.equals("403")) {
                return ResponseEntity.status(HttpStatus.OK).body(
                    new AccountInfoNotFound(ResponseStatus.FIVEZ3.getText(), ResponseStatus.FIVEZ3.getValue(), false)
                );
            }

            String spiltData = responseData.replace(",DATA::DATA,", "");
            spiltData = spiltData.replace("\"", "");
            String[] requiredData = spiltData.split("\\|", -1);
            
            if (requiredData.length < 1) {
                return ResponseEntity.status(HttpStatus.OK).body(
                    new AccountInfoNotFound(ResponseStatus.FIVEZ0.getText(), ResponseStatus.FIVEZ0.getValue(), false)
                );
            }

            String statusCode = requiredData[0];

            if (statusCode.equals("00")) {
                CustomerDetailsBanglaQr customerDetails = new CustomerDetailsBanglaQr();
                
                if (requiredData.length > 20) {
                    customerDetails.setName(requiredData[1]);
                    customerDetails.setCellPhone(requiredData[2]);
                    customerDetails.setNationalId(requiredData[3]);
                    customerDetails.setDateOfBirth(requiredData[4]);
                    customerDetails.setGender(requiredData[5]);
                    customerDetails.setFatherName(requiredData[6]);
                    customerDetails.setMotherName(requiredData[7]);

                    customerDetails.setPresentAddress(requiredData[8]);
                    customerDetails.setPresentDivision(requiredData[9]);
                    customerDetails.setPresentDistrict(requiredData[10]);
                    customerDetails.setPresentUpazila(requiredData[11]);
                    customerDetails.setPresentPostCode(requiredData[12]);
                    customerDetails.setPresentCountry(requiredData[13]);

                    customerDetails.setPermanentAddress(requiredData[14]);
                    customerDetails.setPermanentDivision(requiredData[15]);
                    customerDetails.setPermanentDistrict(requiredData[16]);
                    customerDetails.setPermanentUpazila(requiredData[17]);
                    customerDetails.setPermanentPostOffice(requiredData[18]);
                    customerDetails.setPermanentCountry(requiredData[19]);
                    customerDetails.setCoCode(requiredData[20]);
                }

                customerDetails.setMessage(ResponseStatus.TWOZ0.getText());
                customerDetails.setResponseCode(ResponseStatus.TWOZ0.getValue());
                customerDetails.setOfsRequest(requestOFS);
                customerDetails.setOfsResponse(responseData);

                return ResponseEntity.status(HttpStatus.OK).body(customerDetails);

            } else if (statusCode.equals("01") || responseData.contains("FAIL")) {
                return ResponseEntity.status(HttpStatus.OK).body(
                    new CardInfoNotFound(HttpStatus.OK, ResponseStatus.FOURZ37.getText(), ResponseStatus.FOURZ37.getValue(), false)
                );
            } else {
                String secondStatusCode = requiredData.length > 2 ? requiredData[2] : "";
                AccountInfoNotFound accountInfoNotFound = null;
                
                if (secondStatusCode.equals("1001")) {
                    accountInfoNotFound = new AccountInfoNotFound(ResponseStatus.FOURZ13.getText(), ResponseStatus.FOURZ13.getValue(), false);
                } else if (secondStatusCode.equals("1002")) {
                    accountInfoNotFound = new AccountInfoNotFound(ResponseStatus.FOURZ32.getText(), ResponseStatus.FOURZ32.getValue(), false);
                } else if (secondStatusCode.equals("1003")) {
                    accountInfoNotFound = new AccountInfoNotFound(ResponseStatus.FOURZ33.getText(), ResponseStatus.FOURZ33.getValue(), false);
                } else if (secondStatusCode.equals("1004") || secondStatusCode.equals("1005")) {
                    accountInfoNotFound = new AccountInfoNotFound(ResponseStatus.FOURZ21.getText(), ResponseStatus.FOURZ21.getValue(), false);
                } else {
                    accountInfoNotFound = new AccountInfoNotFound(ResponseStatus.FIVEZ0.getText(), ResponseStatus.FIVEZ0.getValue(), false);
                }
                
                return ResponseEntity.status(HttpStatus.OK).body(accountInfoNotFound);
            }

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.OK).body(
                new AccountInfoNotFound(ResponseStatus.FIVEZ0.getText(), ResponseStatus.FIVEZ0.getValue(), false)
            );
        }
    }
}
