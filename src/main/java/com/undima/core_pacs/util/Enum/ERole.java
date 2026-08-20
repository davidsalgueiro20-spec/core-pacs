package com.undima.core_pacs.util.Enum;

import lombok.Getter;

@Getter
public enum ERole {
    ROLE_ADMIN("Administrador", "Acesso total às configurações do sistema e gestão de utilizadores"),
    ROLE_RADIOLOGIST("Radiologista", "Emissão, revisão e assinatura de laudos radiológicos"),
    ROLE_DOCTOR("Médico Solicitante", "Visualização de exames e laudos dos seus pacientes"),
    ROLE_TECHNICIAN("Técnico de Radiologia", "Operação de equipamentos, captura e envio de exames (DICOM Store)"),
    ROLE_CLINICAL_DIRECTOR("Director Clínico", "Supervisão clínica, validação de laudos, estatísticas de produtividade e auditoria clínica");

    private final String label;
    private final String description;

    ERole(String label, String description) {
        this.label = label;
        this.description = description;
    }
}