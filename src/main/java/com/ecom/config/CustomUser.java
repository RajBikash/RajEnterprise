package com.ecom.config;

import java.util.Arrays;
import java.util.Collection;


import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.ecom.model.UserDtls;

public class CustomUser implements UserDetails {
	

    /**
	 * ata ami add korechi
	 */
	private static final long serialVersionUID = 1L;
	
	private UserDtls user;

    public CustomUser(UserDtls user) {
        this.user = user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        SimpleGrantedAuthority authority=new SimpleGrantedAuthority(user.getRole());
        return Arrays.asList(authority);
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getEmail();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;  // You can customize based on your DB values if needed
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;  // You can add "locked" flag in UserDtls if required
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return user.getAccountNonLocked();
    }

    @Override
    public boolean isEnabled() {
        return user.getIsEnable(); // You can customize if you have a field like `enabled` in UserDtls
    }

   
}
