package com.example.CyTech_ECsite.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.CyTech_ECsite.model.User;
import com.example.CyTech_ECsite.repository.UserRepository;
import com.example.CyTech_ECsite.security.LoginUserDetails;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

	 private final UserRepository userRepository;

	    public UserDetailsServiceImpl(UserRepository userRepository) {
	        this.userRepository = userRepository;
	    }

	    @Override
	    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
	        User user = userRepository.findByEmail(email)
	                .orElseThrow(() -> new UsernameNotFoundException("User not found with email: " + email));

	        return new LoginUserDetails(user);
	    }
}
