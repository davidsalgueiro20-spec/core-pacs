package com.undima.core_pacs.config;

import com.undima.core_pacs.entity.Institution;
import com.undima.core_pacs.repository.InstitutionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Slf4j
@Component
// Executa primeiro para que a instituição já exista
@Order(1)
@RequiredArgsConstructor
public class InstitutionSeeder implements CommandLineRunner{

    private final InstitutionRepository institutionRepository;

    @Override
    public void run(String... args) {
        if (!institutionRepository.existsById(1L)) {
            log.info("Nenhuma instituição padrão encontrada. A criar instituição ID 1...");
            Institution institution = new Institution();
            institution.setId(1L);
            institution.setName("Hospital Central do Lubango");
            institution.setCode("HCL");
            institution.setActive(true);
            institutionRepository.save(institution);
            log.info("Instituição padrão criada com sucesso! ID: 1 | Nome: 'Hospital Central do Lubango'");
        }
    }
}
