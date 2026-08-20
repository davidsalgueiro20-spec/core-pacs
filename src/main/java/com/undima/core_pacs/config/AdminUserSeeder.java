package com.undima.core_pacs.config;

import com.undima.core_pacs.entity.User;
import com.undima.core_pacs.repository.UserRepository;
import com.undima.core_pacs.util.Enum.ERole;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
@Order(2)
public class AdminUserSeeder implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            log.info("Nenhum utilizador encontrado na base de dados. A criar utilizador ADMIN padrão...");

            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123")); // Password padrão encriptada
            admin.setEmail("admin@undima.com");
            admin.setFullName("Administrador do Sistema");
            admin.setRoles(Set.of(ERole.ROLE_ADMIN));
            admin.setActive(true);

            userRepository.save(admin);
            log.info("Utilizador ADMIN criado com sucesso! Username: 'admin' | Password: 'admin123'");
        }
    }
}
