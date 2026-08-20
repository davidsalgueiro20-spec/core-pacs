package com.undima.core_pacs.service;
import com.undima.core_pacs.dto.PageResponse;
import com.undima.core_pacs.dto.request.InstitutionRequestDTO;
import com.undima.core_pacs.dto.response.InstitutionResponseDTO;
import com.undima.core_pacs.entity.Institution;
import com.undima.core_pacs.repository.InstitutionRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class InstitutionService {
    private final InstitutionRepository institutionRepository;

    @Transactional
    public InstitutionResponseDTO createInstitution(InstitutionRequestDTO dto) {
        if (institutionRepository.existsByCode(dto.getCode())) {
            throw new IllegalArgumentException("Já existe uma instituição cadastrada com o código: " + dto.getCode());
        }

        Institution institution = Institution.builder()
                .name(dto.getName())
                .code(dto.getCode())
                .taxId(dto.getTaxId())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .address(dto.getAddress())
                .active(dto.getActive() != null ? dto.getActive() : true)
                .build();

        Institution saved = institutionRepository.save(institution);
        return InstitutionResponseDTO.toResponseDTO(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<InstitutionResponseDTO> findAllInstitutions(Pageable pageable) {
        Page<InstitutionResponseDTO> page = institutionRepository.findAll(pageable)
                .map(InstitutionResponseDTO::toResponseDTO);

        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public InstitutionResponseDTO findInstitutionById(Long id) {
        return institutionRepository.findById(id)
                .map(InstitutionResponseDTO::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Instituição não encontrada com o ID: " + id));
    }

    @Transactional
    public InstitutionResponseDTO updateInstitution(Long id, InstitutionRequestDTO dto) {
        Institution institution = institutionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Instituição não encontrada com o ID: " + id));

        institution.setName(dto.getName());
        institution.setTaxId(dto.getTaxId());
        institution.setEmail(dto.getEmail());
        institution.setPhone(dto.getPhone());
        institution.setAddress(dto.getAddress());
        if (dto.getActive() != null) {
            institution.setActive(dto.getActive());
        }

        Institution updated = institutionRepository.save(institution);
        return InstitutionResponseDTO.toResponseDTO(updated);
    }

    @Transactional
    public InstitutionResponseDTO uploadLogo(Long id, MultipartFile file) {
        Institution institution = institutionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Instituição não encontrada com o ID: " + id));

        String path = "/uploads/logos/institution-" + id + "-" + file.getOriginalFilename();
        institution.setLogoUrl(path);

        Institution updated = institutionRepository.save(institution);
        return InstitutionResponseDTO.toResponseDTO(updated);
    }
}
