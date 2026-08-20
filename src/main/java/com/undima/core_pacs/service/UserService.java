package com.undima.core_pacs.service;

import com.undima.core_pacs.annotation.Auditable;
import com.undima.core_pacs.dto.PageResponse;
import com.undima.core_pacs.dto.request.UserRequestDTO;
import com.undima.core_pacs.dto.response.UserResponseDTO;
import com.undima.core_pacs.entity.User;
import com.undima.core_pacs.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponseDTO createUser(UserRequestDTO dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException("O username informado já existe.");
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("O email informado já está em uso.");
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword())); // Encripta a password antes de guardar
        user.setEmail(dto.getEmail());
        user.setFullName(dto.getFullName());
        user.setRoles(dto.getRoles());
        user.setActive(true);
        User savedUser = userRepository.save(user);
        return UserResponseDTO.fromEntity(savedUser);
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponseDTO> findAll(Pageable pageable) {
        Page<UserResponseDTO> page = userRepository.findAll(pageable)
                .map(UserResponseDTO::fromEntity);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public UserResponseDTO findById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilizador não encontrado com o ID: " + id));
        return UserResponseDTO.fromEntity(user);
    }

    @Transactional
    public void toggleUserStatus(Long id, boolean active) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilizador não encontrado"));
        user.setActive(active);
        userRepository.save(user);
    }
}
