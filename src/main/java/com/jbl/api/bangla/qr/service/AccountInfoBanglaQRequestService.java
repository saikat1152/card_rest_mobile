// package com.jbl.api.bangla.qr.service;

// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.stereotype.Service;
// import org.springframework.transaction.annotation.Transactional;

// import com.fasterxml.jackson.databind.JsonNode;
// import com.fasterxml.jackson.databind.ObjectMapper;
// import com.jbl.api.bangla.qr.model.AccountInfoBanglaQR;
// import com.jbl.api.bangla.qr.repository.AccountInfoBanglaQRRepository;

// @Service
// @Transactional(readOnly = true)
// public class AccountInfoBanglaQRequestService {

//     @Autowired
//     private AccountInfoBanglaQRRepository accountInfoBanglaQRRepository;

//     private final ObjectMapper objectMapper = new ObjectMapper();

//     @Transactional(readOnly = false)
//     public AccountInfoBanglaQR save(AccountInfoBanglaQR entity) {
//         return accountInfoBanglaQRRepository.save(entity);
//     }

// }
