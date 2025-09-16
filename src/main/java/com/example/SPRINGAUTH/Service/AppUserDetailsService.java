package com.example.SPRINGAUTH.Service;

import com.example.SPRINGAUTH.Models.Users;
import com.example.SPRINGAUTH.Repository.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
@Service
@RequiredArgsConstructor
public class AppUserDetailsService implements UserDetailsService {
 @Autowired
 UserRepo UR;
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Users USER=UR.findByEmail(email)
                .orElseThrow(()-> new UsernameNotFoundException("Email isnt found:"+email));

        return new User(USER.getEmail(), USER.getPassword(), new ArrayList<>());
    }
}
