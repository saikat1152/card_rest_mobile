package com.jbl.api.bangla.qr.service;

import com.jbl.api.bangla.qr.config.JwtUserProp;
import com.jbl.api.bangla.qr.model.JwtUser;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Getter
public class JwtUserService {

    private Map<Integer, JwtUser> jwtUsers = new ConcurrentHashMap<>();

    private final CompanyService companyService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUserProp jwtProps;

    @Autowired
    public JwtUserService(CompanyService companyService, PasswordEncoder passwordEncoder, JwtUserProp jwtProps) {
        this.companyService = companyService;
        this.passwordEncoder = passwordEncoder;
        this.jwtProps = jwtProps;
    }

    @PostConstruct
    private void initializeUsers() {
        JwtUser user = new JwtUser();
        user.setJwtUserId(jwtProps.getId());
        user.setCompany(companyService.getCompanyById(1001));
        user.setBasicToken(jwtProps.getBasicToken());
        user.setWhitelistIp(jwtProps.getAllowedIps());
        user.setUsername(jwtProps.getUsername());
        user.setPassword(passwordEncoder.encode(jwtProps.getPassword()));
        user.setStatus(true);
        
        jwtUsers.put(jwtProps.getId(), user);
    }

    public JwtUser findByUserName(String username) {
        for(JwtUser user : jwtUsers.values()){
            if(user.getUsername().equals(username)){
                return user;
            }
        }
        return null;
    }
}
