package com.jbl.api.bangla.qr.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "jwt")
@Getter
@Setter
public class JwtUserProp {
    private int id;
    private String username;
    private String password;
    private String basicToken;
    private String allowedIps;
}
