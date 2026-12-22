package com.example.beautysalon.security;

import com.example.beautysalon.model.UserAccount;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class CustomUserDetails implements UserDetails {

    private final UserAccount account;

    public CustomUserDetails(UserAccount account) {
        this.account = account;
    }

    @Override
    public String getUsername() {
        return account.getUsername();
    }

    @Override
    public String getPassword() {
        return account.getPassword();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(
                new SimpleGrantedAuthority(
                        "ROLE_" + account.getRole().name()
                )
        );
    }

    public String getClientPhone() {
        return account.getClientPhone();
    }

    public Integer getEmployeeId() {
        return account.getEmployeeId();
    }
}