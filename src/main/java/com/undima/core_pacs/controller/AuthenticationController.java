package com.undima.core_pacs.controller;

import com.undima.core_pacs.annotation.Auditable;
import com.undima.core_pacs.dto.request.LoginRequestDTO;
import com.undima.core_pacs.dto.response.JwtResponseDTO;
import com.undima.core_pacs.security.JwtTokenProvider;
import com.undima.core_pacs.util.Enum.ERole;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/authentication")
@RequiredArgsConstructor
@Tag(name = "Autenticação", description = "Endpoints para login e gestão de tokens")
public class AuthenticationController {
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;

    // End-point final: POST /api/authentication/login
    @PostMapping("/login")
    @Operation(summary = "Realizar login e obter o token JWT")
    public ResponseEntity<JwtResponseDTO> authenticateUser(@Valid @RequestBody LoginRequestDTO loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = tokenProvider.generateToken(authentication);
        // Mapeamento seguro sem rebentar com IllegalArgumentException
        Set<ERole> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(role -> {
                    // Tenta converter diretamente (ex: ADMIN)
                    try {
                        return ERole.valueOf(role);
                    } catch (IllegalArgumentException e1) {
                        // Se falhar e começar por ROLE_, remove o prefixo (ex: ROLE_ADMIN -> ADMIN)
                        if (role.startsWith("ROLE_")) {
                            try {
                                return ERole.valueOf(role.substring(5));
                            } catch (IllegalArgumentException e2) {
                                return null;
                            }
                        }
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        return ResponseEntity.ok(JwtResponseDTO.builder()
                .token(jwt)
                .username(loginRequest.getUsername())
                .roles(roles)
                .build());
    }
}
