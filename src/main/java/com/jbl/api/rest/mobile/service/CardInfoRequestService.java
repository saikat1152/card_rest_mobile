package com.jbl.api.rest.mobile.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jbl.api.rest.mobile.model.CardEnqInfo;
import com.jbl.api.rest.mobile.repository.CardInfoRequestRepository;

@Service
@Transactional(readOnly = true)
public class CardInfoRequestService {

    @Autowired
    private CardInfoRequestRepository cardInfoRequestRepository;

    @Transactional(readOnly = false)
    public CardEnqInfo save(CardEnqInfo entity) {
        return cardInfoRequestRepository.save(entity);
    }

}