package com.app.rdv.security.controllers;


import com.app.rdv.security.entities.AppRole;
import com.app.rdv.security.entities.AppUser;
import com.app.rdv.security.service.IServiceAuthentification;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth/")

public class AuthenticationController {
    @Autowired
    private IServiceAuthentification serviceAuthentication;
    private final AuthenticationManager authenticationManager;
    private final JwtEncoder jwtEncoder;



    // 1. Ajouter un nouvel utilisateur
    @PostMapping("adduser")
    public ResponseEntity<?> addUser(@Validated @RequestBody AppUser appUser) {
        try {
            AppUser savedUser = serviceAuthentication.createAppUser(appUser);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of(
                            "message", "Utilisateur créé avec succès",
                            "username", savedUser.getUsername(),
                            "id", savedUser.getId()
                    ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // 2. Ajouter un nouveau rôle
    @PostMapping("addrole")
    public ResponseEntity<?> addRole(@Validated @RequestBody AppRole appRole) {
        try {
            AppRole savedRole = serviceAuthentication.createAppRole(appRole);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of(
                            "message", "Rôle créé avec succès",
                            "role", savedRole.getRole(),
                            "id", savedRole.getId()
                    ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("addroletouser")
    public ResponseEntity<?> addRoleToUser(@Validated @RequestBody Map<String, String> requestBody) {

        // Récupération des valeurs à partir de la Map
        String username = requestBody.get("username");
        String roleName = requestBody.get("roleName");

        // Vérification de la présence des champs (optionnel mais recommandé)
        if (username == null || roleName == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Les champs 'username' et 'roleName' sont obligatoires."));
        }

        try {
            serviceAuthentication.addRoleToUser(username, roleName);

            return ResponseEntity.ok(Map.of(
                    "message", "Rôle '" + roleName + "' ajouté à l'utilisateur '" + username + "' avec succès"
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }


    @GetMapping("/profile")
    public Map<String, Object> profile(Authentication authentication) {

        Map<String, Object> data = new HashMap<>();
        data.put("username", authentication.getName());
        data.put("roles", authentication.getAuthorities());

        return data;
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestParam String username, @RequestParam String password) {

        // 🔐 Authentification de l’utilisateur
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
        );

        // 📌 Extraction des rôles comme scope JWT
        String scope = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(" "));

        Instant now = Instant.now();

        // 🧾 Claims du JWT
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuedAt(now)
                .expiresAt(now.plus(Duration.ofMinutes(10)))
                .subject(username)
                .claim("scope", scope)
                .build();

        // ⚙️ IMPORTANT : utiliser **HS256** pour que Spring accepte le token
        JwtEncoderParameters params = JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                claims
        );

        // 🔑 Génération du token
        String token = jwtEncoder.encode(params).getTokenValue();

        return Map.of("access-token", token);
    }

}
