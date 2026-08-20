package com.undima.core_pacs.integration;
import com.undima.core_pacs.dto.orthanc.OrthancSeriesDTO;
import com.undima.core_pacs.dto.orthanc.OrthancStudyDTO;
import com.undima.core_pacs.dto.orthanc.OrthancUploadResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
@Slf4j
public class OrthancApiClient {

    private final RestClient restClient;

    public OrthancApiClient(
            @Value("${orthanc.url}") String orthancUrl,
            @Value("${orthanc.username}") String username,
            @Value("${orthanc.password}") String password) {

        this.restClient = RestClient.builder()
                .baseUrl(orthancUrl)
                .defaultHeaders(headers -> headers.setBasicAuth(username, password))
                .build();
    }

    /**
     * Envia um ficheiro binário DICOM (.dcm) para o Orthanc
     */
    public OrthancUploadResponse uploadDicomFile(byte[] dicomBytes) {
        return restClient.post()
                .uri("/instances")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(new ByteArrayResource(dicomBytes))
                .retrieve()
                .body(OrthancUploadResponse.class);
    }

    /**
     * Consulta os metadados completos de um estudo pelo ID interno do Orthanc
     */
    public OrthancStudyDTO getStudyById(String orthancStudyId) {
        return restClient.get()
                .uri("/studies/{id}", orthancStudyId)
                .retrieve()
                .body(OrthancStudyDTO.class);
    }

    /**
     * Obtém a lista de IDs de todos os estudos no Orthanc
     */
    @SuppressWarnings("unchecked")
    public List<String> getAllStudies() {
        return restClient.get()
                .uri("/studies")
                .retrieve()
                .body(List.class);
    }


    public OrthancSeriesDTO getSeriesById(String orthancSerieId) {
        try {
            return restClient.get()
                    .uri("/series/{id}", orthancSerieId)
                    .retrieve()
                    .body(OrthancSeriesDTO.class);
        } catch (Exception e) {
            log.warn("Erro ao consultar a série [{}] no Orthanc: {}", orthancSerieId, e.getMessage());
            return null;
        }
    }
}

