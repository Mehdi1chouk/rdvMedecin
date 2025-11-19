package com.app.rdv.security.service;

import com.app.rdv.security.entities.AppUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImp implements UserDetailsService {

    private final IServiceAuthentification iServiceAuthentication;

    @Autowired
    public UserDetailsServiceImp(IServiceAuthentification iServiceAuthentication) {
        this.iServiceAuthentication = iServiceAuthentication;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUser appUser = iServiceAuthentication.LoadUserByUsername(username);

        if (appUser == null) {
            throw new UsernameNotFoundException("User with username '" + username + "' does not exist.");
        }

        // Convertir les rôles en tableau de String
        String[] roles = appUser.getRoles().stream()
                .map(role -> role.getRole())
                .toArray(String[]::new);

        // Construire l'objet UserDetails
        return User.withUsername(appUser.getUsername())
                .password(appUser.getPassword())
                .roles(roles)
                .build();
    }
}
