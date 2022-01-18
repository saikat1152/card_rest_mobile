package com.jbl.api.rest.mobile.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.jbl.api.rest.mobile.model.JwtUser;
import com.jbl.api.rest.mobile.model.MyUserAccountDetails;
import com.jbl.api.rest.mobile.repository.JwtUserRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

	@Autowired
	private JwtUserRepository jwtUserRepository;


	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		JwtUser user = jwtUserRepository.findByUsername(username);

		if (user == null) {
			throw new UsernameNotFoundException("Not found: " + username);
		}

		return new MyUserAccountDetails(user);
	}

}
