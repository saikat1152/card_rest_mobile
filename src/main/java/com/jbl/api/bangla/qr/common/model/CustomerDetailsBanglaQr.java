package com.jbl.api.bangla.qr.common.model;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class CustomerDetailsBanglaQr {

    private String message;
    private int responseCode;

    private String name;
    private String cellPhone;
    private String nationalId;
    private String dateOfBirth;
    private String gender;
    private String fatherName;
    private String motherName;
    private String presentAddress;
    private String presentDivision;
    private String presentDistrict;
    private String presentUpazila;
    private String presentPostCode;
    private String presentCountry;
    private String permanentAddress;
    private String permanentDivision;
    private String permanentDistrict;
    private String permanentUpazila;
    private String permanentPostOffice;
    private String permanentCountry;
    private String coCode;
    
    private String ofsRequest;
    private String ofsResponse;
}
