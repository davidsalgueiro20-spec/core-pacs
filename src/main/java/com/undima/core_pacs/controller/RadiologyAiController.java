package com.undima.core_pacs.controller;

import com.undima.core_pacs.dto.ai.RadiologyDraftReportDTO;
import com.undima.core_pacs.dto.ai.RadiologyStudyContext;
import com.undima.core_pacs.service.RadiologyAiAssistantService;
import com.undima.core_pacs.util.ConstEndpoint;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;


@RestController
@RequestMapping(ConstEndpoint.ENDPOINT_BASE_V1 + "ai-assistant")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "IA Assistiva", description = "Endpoints para análise radiológica e geração de laudos estruturados")
public class RadiologyAiController {

    private final RadiologyAiAssistantService aiAssistantService;

    @PostMapping(value = "/analyze-generate-report", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Analisar imagem de exame e gerar rascunho de laudo estruturado")
    public ResponseEntity<RadiologyDraftReportDTO> analyzeStudy(
            @RequestPart("context") RadiologyStudyContext context,
            @RequestPart("image") MultipartFile imageFile) throws IOException {

        log.info("Recebido pedido de laudo AI para StudyUID: {}", context.getStudyInstanceUid());
        byte[] imageBytes = null;
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                imageBytes = imageFile.getBytes();
                log.info("Imagem carregada com sucesso. Tamanho: {} bytes, Tipo: {}", imageBytes.length, imageFile.getContentType());
            } catch (IOException e) {
                log.error("Erro ao processar o ficheiro de imagem enviado: {}", e.getMessage(), e);
                return ResponseEntity.badRequest().build();
            }
        }
        RadiologyDraftReportDTO reportDTO = aiAssistantService.analyzeStudy(context, imageBytes);
        return ResponseEntity.ok(reportDTO);
    }

}