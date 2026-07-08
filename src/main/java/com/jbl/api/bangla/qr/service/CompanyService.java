package com.jbl.api.bangla.qr.service;

import com.jbl.api.bangla.qr.model.Company;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CompanyService {

    private Map<Integer, Company> companyMap = new ConcurrentHashMap<>();
    
    public CompanyService() {
        initializeCompanies();
    }

    private void initializeCompanies() {
        Company c1 = new Company();
        c1.setCompanyId(1001);
        c1.setCompanyAddress("Janata Bank Head Office");
        c1.setCompanyName("api-bridge");
        c1.setCountryName("Bangladesh");
        
        companyMap.put(1001, c1);
    }

    public Company getCompanyById(int companyId) {
        return companyMap.get(companyId);
    }

}
