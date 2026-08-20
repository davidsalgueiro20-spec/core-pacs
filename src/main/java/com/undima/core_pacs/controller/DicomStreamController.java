package com.undima.core_pacs.controller;
import com.undima.core_pacs.annotation.Auditable;
import com.undima.core_pacs.util.ConstEndpoint;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(ConstEndpoint.ENDPOINT_BASE_V1 + "dicom")
@Tag(name = "Visualização DICOM", description = "Endpoints para obteção e exibição de arquivos e imagens DICOM")
public class DicomStreamController {

    private final RestClient restClient;
    @Value("${orthanc.url")
    private String orthancUrl;

    public DicomStreamController(
            @Value("${orthanc.url}") String orthancUrl,
            @Value("${orthanc.username}") String username,
            @Value("${orthanc.password}") String password) {
        this.restClient = RestClient.builder()
                .baseUrl(orthancUrl)
                .defaultHeaders(headers -> headers.setBasicAuth(username, password))
                .build();
    }

    /**
     * Download / Stream do arquivo .dcm original de uma instância
     */
    @GetMapping(value = "/instances/{instanceId}/file", produces = "application/dicom")
    @Auditable(action = "DOWNLOAD_DICOM_INSTANCE")
    @Operation(summary = "Obter arquivo DICOM (.dcm)", description = "Retorna o arquivo .dcm bruto de uma instância para consumo no visualizador de imagens")
    public ResponseEntity<byte[]> getDicomInstanceFile(@PathVariable String instanceId) {
        byte[] dicomBytes = restClient.get()
                .uri("/instances/{id}/file", instanceId)
                .accept(MediaType.parseMediaType("application/dicom"))
                .retrieve()
                .body(byte[].class);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/dicom"));
        headers.setContentDisposition(ContentDisposition.inline().filename(instanceId + ".dcm").build());
        return new ResponseEntity<>(dicomBytes, headers, HttpStatus.OK);
    }

    /**
     * Obter a pré-visualização em PNG de uma instância DICOM
     */
    @GetMapping(value = "/instances/{instanceId}/preview", produces = MediaType.IMAGE_PNG_VALUE)
    @Auditable(action = "PREVIEW_DICOM_INSTANCE")
    @Operation(summary = "Obter pré-visualização em PNG", description = "Retorna a renderização em imagem PNG de uma instância DICOM para exibições rápidas/miniaturas")
    public ResponseEntity<byte[]> getDicomInstancePreview(@PathVariable String instanceId) {
        byte[] imageBytes = restClient.get()
                .uri("/instances/{id}/preview", instanceId)
                .accept(MediaType.IMAGE_PNG)
                .retrieve()
                .body(byte[].class);
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .body(imageBytes);
    }

    @GetMapping("/studies/uid/{studyInstanceUid}/instances")
    @Auditable(action = "LIST_STUDY_INSTANCES_BY_UID")
    @Operation(
            summary = "Listar IDs das instâncias pelo StudyInstanceUID",
            description = "Busca o ID interno do Orthanc via StudyInstanceUID e retorna a lista de IDs de instâncias"
    )
    public ResponseEntity<List<String>> getInstancesByStudyInstanceUid(@PathVariable String studyInstanceUid) {
        //Pesquisa o estudo pelo StudyInstanceUID (/tools/find retorna uma lista simples de Strings)
        Map<String, Object> query = Map.of(
                "Level", "Study",
                "Query", Map.of("StudyInstanceUID", studyInstanceUid)
        );
        List<String> orthancStudyIds = restClient.post()
                .uri("/tools/find")
                .contentType(MediaType.APPLICATION_JSON)
                .body(query)
                .retrieve()
                .body(new ParameterizedTypeReference<List<String>>() {});
        if (orthancStudyIds == null || orthancStudyIds.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        String orthancStudyId = orthancStudyIds.get(0);
        // Busca as séries do estudo.
        // O Orthanc pode retornar Objetos para cada série dependendo da versão/configuração.
        // Usamos List<Map<String, Object>> para evitar MismatchedInputException.
        List<Map<String, Object>> seriesList = restClient.get()
                .uri("/studies/{id}/series", orthancStudyId)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(new ParameterizedTypeReference<List<Map<String, Object>>>() {});
        if (seriesList == null || seriesList.isEmpty()) {
            return ResponseEntity.ok(Collections.emptyList());
        }
        // Itera sobre cada série e extrai os IDs das instâncias
        List<String> allInstanceIds = new ArrayList<>();
        for (Map<String, Object> series : seriesList) {
            // Extrai o ID da série tratada como objeto
            String seriesId = (String) series.get("ID");
            if (seriesId == null) {
                // Caso o endpoint retorne diretamente a String do ID em algumas APIs legadas
                Object idObj = series.get("MainDicomTags");
                if (idObj == null && series.containsKey("UUID")) {
                    seriesId = (String) series.get("UUID");
                }
            }
            if (seriesId != null) {
                // Busca as instâncias da série tratando a resposta como Lista de Objetos
                List<Map<String, Object>> instances = restClient.get()
                        .uri("/series/{id}/instances", seriesId)
                        .accept(MediaType.APPLICATION_JSON)
                        .retrieve()
                        .body(new ParameterizedTypeReference<List<Map<String, Object>>>() {});
                if (instances != null) {
                    for (Map<String, Object> instance : instances) {
                        String instanceId = (String) instance.get("ID");
                        if (instanceId != null) {
                            allInstanceIds.add(instanceId);
                        }
                    }
                }
            }
        }
        return ResponseEntity.ok(allInstanceIds);
    }
}