package com.app.rdv.security.service;

import com.app.rdv.security.entities.AppRole;
import com.app.rdv.security.entities.AppUser;
import com.app.rdv.security.repository.AppRoleRepository;
import com.app.rdv.security.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;

@Service
@Transactional
@RequiredArgsConstructor

public class ServiceAuthentification implements IServiceAuthentification {

    @Autowired
    private  AppUserRepository appUserRepository;
    @Autowired
    private  AppRoleRepository appRoleRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public AppUser createAppUser(AppUser appUser) {
        // Vérifier si le username existe déjà
        if (appUserRepository.findByUsername(appUser.getUsername()).isPresent()) {
            throw new RuntimeException("Username already exists !");
        }

        // Cryptage du mot de passe
        appUser.setPassword(passwordEncoder.encode(appUser.getPassword()));

        // Initialisation de la liste des rôles
        if (appUser.getRoles() == null) {
            appUser.setRoles(new ArrayList<>());
        }

        return appUserRepository.save(appUser);
    }

    @Override
    public AppRole createAppRole(AppRole appRole) {
        // Vérifier l'unicité du role
        if (appRoleRepository.findByRole(appRole.getRole()).isPresent()) {
            throw new RuntimeException("Erreur : Le rôle '"
                    + appRole.getRole() + "' existe déjà.");
        }

        return appRoleRepository.save(appRole);
    }

    @Override
    public void addRoleToUser(String username, String role) {
        AppUser appUser = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found!"));

        AppRole appRole = appRoleRepository.findByRole(role)
                .orElseThrow(() -> new RuntimeException("Role not found!"));

        appUser.getRoles().add(appRole);
        appUserRepository.save(appUser);
    }

    @Override
    public AppUser LoadUserByUsername(String username) {
        return appUserRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found!"));
    }
}
