package com.jbl.api.bangla.qr.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.jbl.api.bangla.qr.model.JwtUser;
import com.jbl.api.bangla.qr.model.MyUserAccountDetails;

@Service
public class CustomUserDetailsService implements UserDetailsService {

	@Autowired
	private JwtUserService jwtUserService;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		JwtUser user = jwtUserService.findByUserName(username);

		if (user == null) {
			throw new UsernameNotFoundException("Not found: " + username);
		}

		return new MyUserAccountDetails(user);
	}

}
